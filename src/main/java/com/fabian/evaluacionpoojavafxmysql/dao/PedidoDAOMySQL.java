package com.fabian.evaluacionpoojavafxmysql.dao;

import com.fabian.evaluacionpoojavafxmysql.db.ConexionDB;
import com.fabian.evaluacionpoojavafxmysql.exception.PersistenciaException;
import com.fabian.evaluacionpoojavafxmysql.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PedidoDAOMySQL implements PedidoDAO {
    private static final String SQL_INSERTAR_PEDIDO = """
            INSERT INTO pedido
                (codigo_comanda, nombre_preparacion, cantidad, modalidad, estado, tipo, id_cliente)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String SQL_INSERTAR_EMPANADA =
            "INSERT INTO empanada (codigo_comanda, tipo_masa, relleno) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_PLATO =
            "INSERT INTO plato_carta (codigo_comanda, preparacion_base, agregado) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_POSTRE =
            "INSERT INTO postre_casero (codigo_comanda, variedad, tamano_porcion) VALUES (?, ?, ?)";

    // El orden por largo y luego por texto deja A2 antes que A10.
    private static final String SQL_LISTAR = """
            SELECT p.codigo_comanda, p.nombre_preparacion, p.cantidad, p.modalidad, p.estado, p.tipo,
                   c.id_cliente, c.nombre_completo, c.numero_mesa,
                   e.tipo_masa, e.relleno,
                   pc.preparacion_base, pc.agregado,
                   po.variedad, po.tamano_porcion
            FROM pedido p
            LEFT JOIN cliente c ON c.id_cliente = p.id_cliente
            LEFT JOIN empanada e ON e.codigo_comanda = p.codigo_comanda
            LEFT JOIN plato_carta pc ON pc.codigo_comanda = p.codigo_comanda
            LEFT JOIN postre_casero po ON po.codigo_comanda = p.codigo_comanda
            ORDER BY CHAR_LENGTH(p.codigo_comanda), p.codigo_comanda
            """;
    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE pedido SET estado = ? WHERE codigo_comanda = ?";
    // Las subtablas se borran solas por ON DELETE CASCADE.
    private static final String SQL_ELIMINAR = "DELETE FROM pedido WHERE codigo_comanda = ?";

    private final ClienteDAO clienteDAO;

    public PedidoDAOMySQL(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    @Override
    public void insertar(Pedido pedido) {
        Cliente cliente = pedido.getCliente();
        boolean clienteNuevo = cliente.getId() == 0;
        boolean confirmado = false;

        try (Connection conexion = ConexionDB.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                if (clienteNuevo) {
                    clienteDAO.insertar(conexion, cliente);
                }
                insertarPedido(conexion, pedido);
                insertarDetalle(conexion, pedido);
                conexion.commit();
                confirmado = true;
            } finally {
                // Cubre tanto SQLException como cualquier otra falla a mitad de camino.
                if (!confirmado) {
                    conexion.rollback();
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo guardar el pedido " + pedido.getCodigoComanda() + ".", e);
        } finally {
            if (clienteNuevo && !confirmado) {
                cliente.setId(0); // el id asignado se deshizo con el rollback
            }
        }
    }

    private void insertarPedido(Connection conexion, Pedido pedido) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_PEDIDO)) {
            sentencia.setString(1, pedido.getCodigoComanda());
            sentencia.setString(2, pedido.getNombrePreparacion());
            sentencia.setInt(3, pedido.getCantidad());
            sentencia.setString(4, pedido.getModalidad().name());
            sentencia.setString(5, pedido.getEstado().name());
            sentencia.setString(6, pedido.getTipo().name());
            sentencia.setInt(7, pedido.getCliente().getId());
            sentencia.executeUpdate();
        }
    }

    private void insertarDetalle(Connection conexion, Pedido pedido) throws SQLException {
        String codigo = pedido.getCodigoComanda();
        switch (pedido) {
            case Empanada e -> ejecutarDetalle(conexion, SQL_INSERTAR_EMPANADA,
                    codigo, e.getTipoMasa(), e.getRelleno());
            case PlatoCarta p -> ejecutarDetalle(conexion, SQL_INSERTAR_PLATO,
                    codigo, p.getPreparacionBase(), p.getAgregado());
            case PostreCasero p -> ejecutarDetalle(conexion, SQL_INSERTAR_POSTRE,
                    codigo, p.getVariedad(), p.getTamanoPorcion());
            default -> throw new PersistenciaException("Tipo de pedido no soportado: " + pedido.getTipo());
        }
    }

    private void ejecutarDetalle(Connection conexion, String sql, String codigo,
                                 Enum<?> primero, Enum<?> segundo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            sentencia.setString(2, primero.name());
            sentencia.setString(3, segundo.name());
            sentencia.executeUpdate();
        }
    }

    @Override
    public List<Pedido> listarTodos() {
        List<Pedido> pedidos = new ArrayList<>();
        Map<Integer, Cliente> clientes = new HashMap<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet fila = sentencia.executeQuery()) {
            while (fila.next()) {
                int idCliente = fila.getInt("id_cliente");
                Cliente cliente = clientes.get(idCliente);
                if (cliente == null) {
                    cliente = new Cliente(idCliente,
                            fila.getString("nombre_completo"), fila.getInt("numero_mesa"));
                    clientes.put(idCliente, cliente);
                }
                pedidos.add(mapearPedido(fila, cliente));
            }
            return pedidos;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron listar los pedidos.", e);
        }
    }

    private Pedido mapearPedido(ResultSet fila, Cliente cliente) throws SQLException {
        String codigo = fila.getString("codigo_comanda");
        String nombre = fila.getString("nombre_preparacion");
        int cantidad = fila.getInt("cantidad");
        Modalidad modalidad = leerEnum(fila, "modalidad", Modalidad.class);
        EstadoPedido estado = leerEnum(fila, "estado", EstadoPedido.class);

        return switch (leerEnum(fila, "tipo", TipoPedido.class)) {
            case EMPANADA -> new Empanada(codigo, nombre, cantidad, modalidad, cliente, estado,
                    leerEnum(fila, "tipo_masa", TipoMasa.class),
                    leerEnum(fila, "relleno", Relleno.class));
            case PLATO_CARTA -> new PlatoCarta(codigo, nombre, cantidad, modalidad, cliente, estado,
                    leerEnum(fila, "preparacion_base", PreparacionBase.class),
                    leerEnum(fila, "agregado", Agregado.class));
            case POSTRE_CASERO -> new PostreCasero(codigo, nombre, cantidad, modalidad, cliente, estado,
                    leerEnum(fila, "variedad", VariedadPostre.class),
                    leerEnum(fila, "tamano_porcion", TamanoPorcion.class));
        };
    }

    /** Un valor nulo indica un pedido sin su fila en la subtabla. */
    private <E extends Enum<E>> E leerEnum(ResultSet fila, String columna, Class<E> tipo)
            throws SQLException {
        String valor = fila.getString(columna);
        if (valor == null) {
            throw new PersistenciaException("El pedido " + fila.getString("codigo_comanda")
                    + " tiene datos incompletos (" + columna + ").");
        }
        return Enum.valueOf(tipo, valor);
    }

    @Override
    public boolean actualizarEstado(String codigoComanda, EstadoPedido estado) {
        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            sentencia.setString(1, estado.name());
            sentencia.setString(2, codigoComanda);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar el estado del pedido " + codigoComanda + ".", e);
        }
    }

    @Override
    public boolean eliminar(String codigoComanda) {
        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setString(1, codigoComanda);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el pedido " + codigoComanda + ".", e);
        }
    }
}
