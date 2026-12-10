package com.fabian.evaluacionpoojavafxmysql.service;

import com.fabian.evaluacionpoojavafxmysql.exception.ReglaNegocioException;
import com.fabian.evaluacionpoojavafxmysql.model.Cliente;
import com.fabian.evaluacionpoojavafxmysql.model.EstadoPedido;
import com.fabian.evaluacionpoojavafxmysql.model.Pedido;
import com.fabian.evaluacionpoojavafxmysql.model.TipoPedido;
import com.fabian.evaluacionpoojavafxmysql.repository.PedidoRepository;

import java.util.List;

public class PedidoService {
    private static final int MAXIMO_PEDIDOS_POR_CLIENTE = 3;
    private static final int CAPACIDAD_EMPANADAS = 25;
    private static final int CAPACIDAD_PLATOS = 12;
    private static final int CAPACIDAD_POSTRES = 10;

    private final PedidoRepository repositorio;

    public PedidoService(PedidoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void registrarPedido(Pedido pedido) {
        List<Pedido> existentes = repositorio.listarTodos();
        validarCodigoUnico(pedido, existentes);

        Cliente cliente = pedido.getCliente();
        repositorio.buscarCliente(cliente.getNombreCompleto(), cliente.getNumeroMesa())
                .ifPresent(guardado -> cliente.setId(guardado.getId()));

        validarMaximoPorCliente(cliente, existentes);
        validarCapacidad(pedido, existentes);
        repositorio.guardar(pedido);
    }

    public List<Pedido> listarPedidos() {
        return repositorio.listarTodos();
    }

    /** Avanza el pedido al estado siguiente, partiendo del estado guardado en la base de datos. */
    public void avanzarEstado(String codigoComanda) {
        Pedido pedido = repositorio.listarTodos().stream()
                .filter(p -> p.getCodigoComanda().equals(codigoComanda))
                .findFirst()
                .orElseThrow(() -> noExiste(codigoComanda));
        pedido.avanzarEstado();
        if (!repositorio.actualizarEstado(codigoComanda, pedido.getEstado())) {
            throw noExiste(codigoComanda);
        }
    }

    public void eliminarPedido(String codigoComanda) {
        if (!repositorio.eliminar(codigoComanda)) {
            throw noExiste(codigoComanda);
        }
    }

    private void validarCodigoUnico(Pedido nuevo, List<Pedido> existentes) {
        boolean duplicado = existentes.stream()
                .anyMatch(p -> p.getCodigoComanda().equals(nuevo.getCodigoComanda()));
        if (duplicado) {
            throw new ReglaNegocioException(
                    "Ya existe un pedido con el código " + nuevo.getCodigoComanda() + ".");
        }
    }

    /** R2: cuentan todos los pedidos del cliente, también los entregados. */
    private void validarMaximoPorCliente(Cliente cliente, List<Pedido> existentes) {
        if (cliente.getId() == 0) {
            return; // cliente nuevo, todavía sin pedidos
        }
        long pedidosDelCliente = existentes.stream()
                .filter(p -> p.getCliente().getId() == cliente.getId())
                .count();
        if (pedidosDelCliente >= MAXIMO_PEDIDOS_POR_CLIENTE) {
            throw new ReglaNegocioException("El cliente " + cliente + " ya tiene el máximo de "
                    + MAXIMO_PEDIDOS_POR_CLIENTE + " pedidos.");
        }
    }

    /** R3: unidades en preparación o por entregar, por tipo de pedido. */
    private void validarCapacidad(Pedido nuevo, List<Pedido> existentes) {
        TipoPedido tipo = nuevo.getTipo();
        int ocupado = existentes.stream()
                .filter(p -> p.getTipo() == tipo && p.getEstado() != EstadoPedido.ENTREGADO)
                .mapToInt(Pedido::getCantidad)
                .sum();
        int capacidad = capacidadDe(tipo);

        if (ocupado + nuevo.getCantidad() > capacidad) {
            throw new ReglaNegocioException("Capacidad de cocina excedida para " + tipo.getEtiqueta()
                    + ": máximo " + capacidad + " unidades activas, cupo disponible: "
                    + Math.max(0, capacidad - ocupado) + ".");
        }
    }

    private int capacidadDe(TipoPedido tipo) {
        return switch (tipo) {
            case EMPANADA -> CAPACIDAD_EMPANADAS;
            case PLATO_CARTA -> CAPACIDAD_PLATOS;
            case POSTRE_CASERO -> CAPACIDAD_POSTRES;
        };
    }

    private ReglaNegocioException noExiste(String codigoComanda) {
        return new ReglaNegocioException("No existe el pedido " + codigoComanda + ".");
    }
}
