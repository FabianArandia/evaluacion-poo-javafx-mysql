package com.fabian.evaluacionpoojavafxmysql.service;

import com.fabian.evaluacionpoojavafxmysql.exception.ReglaNegocioException;
import com.fabian.evaluacionpoojavafxmysql.model.*;
import com.fabian.evaluacionpoojavafxmysql.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PedidoServiceTest {
    private PedidoService servicio;
    private int correlativo;

    @BeforeEach
    void prepararServicio() {
        servicio = new PedidoService(new RepositorioEnMemoria());
        correlativo = 0;
    }

    // ---------- Totales ----------

    @Test
    void totalDeEmpanadasSumaRecargoSoloConMasaDeHoja() {
        assertEquals(9000, empanada(cliente("Ana"), 3, TipoMasa.HOJA).calcularTotal());
        assertEquals(7500, empanada(cliente("Ana"), 3, TipoMasa.TRADICIONAL).calcularTotal());
        assertEquals(7500, empanada(cliente("Ana"), 3, TipoMasa.INTEGRAL).calcularTotal());
    }

    @Test
    void totalDePlatoSumaRecargoSoloConAgregado() {
        assertEquals(24000, plato(cliente("Ana"), 2, Agregado.ENSALADA_CHILENA).calcularTotal());
        assertEquals(24000, plato(cliente("Ana"), 2, Agregado.PAPAS_COCIDAS).calcularTotal());
        assertEquals(20000, plato(cliente("Ana"), 2, Agregado.SIN_AGREGADO).calcularTotal());
    }

    @Test
    void totalDePostreSumaRecargoSoloEnPorcionGrande() {
        assertEquals(8000, postre(cliente("Ana"), 2, TamanoPorcion.GRANDE).calcularTotal());
        assertEquals(6000, postre(cliente("Ana"), 2, TamanoPorcion.NORMAL).calcularTotal());
    }

    // ---------- R2: máximo 3 pedidos por cliente ----------

    @Test
    void rechazaElCuartoPedidoDelMismoCliente() {
        registrarTresPedidos("Ana");

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarPedido(postre(cliente("Ana"), 1, TamanoPorcion.NORMAL)));

        assertTrue(error.getMessage().contains("máximo de 3 pedidos"), error.getMessage());
        assertEquals(3, servicio.listarPedidos().size());
    }

    @Test
    void losPedidosEntregadosSiguenContandoParaElMaximoPorCliente() {
        registrarTresPedidos("Ana");
        entregar("A1");

        assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarPedido(postre(cliente("Ana"), 1, TamanoPorcion.NORMAL)));
    }

    @Test
    void elMaximoEsPorClienteYNoGlobal() {
        registrarTresPedidos("Ana");

        servicio.registrarPedido(postre(cliente("Luis"), 1, TamanoPorcion.NORMAL));

        assertEquals(4, servicio.listarPedidos().size());
    }

    // ---------- R3: capacidad activa por tipo ----------

    @Test
    void admiteHasta25EmpanadasActivas() {
        servicio.registrarPedido(empanada(cliente("Ana"), 10, TipoMasa.HOJA));
        servicio.registrarPedido(empanada(cliente("Luis"), 10, TipoMasa.HOJA));
        servicio.registrarPedido(empanada(cliente("Eva"), 5, TipoMasa.HOJA));

        assertSinCupo(empanada(cliente("Juan"), 1, TipoMasa.HOJA), 0);
    }

    @Test
    void admiteHasta12PlatosActivos() {
        servicio.registrarPedido(plato(cliente("Ana"), 10, Agregado.SIN_AGREGADO));
        servicio.registrarPedido(plato(cliente("Luis"), 2, Agregado.SIN_AGREGADO));

        assertSinCupo(plato(cliente("Juan"), 1, Agregado.SIN_AGREGADO), 0);
    }

    @Test
    void admiteHasta10PostresActivos() {
        servicio.registrarPedido(postre(cliente("Ana"), 10, TamanoPorcion.NORMAL));

        assertSinCupo(postre(cliente("Juan"), 1, TamanoPorcion.NORMAL), 0);
    }

    @Test
    void informaElCupoDisponibleCuandoElPedidoNoCabe() {
        servicio.registrarPedido(postre(cliente("Ana"), 7, TamanoPorcion.NORMAL));

        assertSinCupo(postre(cliente("Luis"), 4, TamanoPorcion.NORMAL), 3);
    }

    @Test
    void unPedidoEntregadoLiberaCapacidad() {
        servicio.registrarPedido(postre(cliente("Ana"), 10, TamanoPorcion.NORMAL));
        entregar("A1");

        servicio.registrarPedido(postre(cliente("Luis"), 10, TamanoPorcion.NORMAL));

        assertEquals(2, servicio.listarPedidos().size());
    }

    @Test
    void cadaTipoTieneSuPropiaCapacidad() {
        servicio.registrarPedido(postre(cliente("Ana"), 10, TamanoPorcion.NORMAL));

        servicio.registrarPedido(plato(cliente("Luis"), 10, Agregado.SIN_AGREGADO));

        assertEquals(2, servicio.listarPedidos().size());
    }

    // ---------- Apoyo ----------

    private void registrarTresPedidos(String nombre) {
        for (int i = 0; i < 3; i++) {
            servicio.registrarPedido(empanada(cliente(nombre), 1, TipoMasa.TRADICIONAL));
        }
    }

    private void entregar(String codigo) {
        servicio.avanzarEstado(codigo); // en cocina
        servicio.avanzarEstado(codigo); // listo para servir
        servicio.avanzarEstado(codigo); // entregado
    }

    private void assertSinCupo(Pedido pedido, int cupoEsperado) {
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarPedido(pedido));
        assertTrue(error.getMessage().contains("cupo disponible: " + cupoEsperado + "."),
                error.getMessage());
    }

    private Cliente cliente(String nombre) {
        return new Cliente(nombre, 1);
    }

    private String siguienteCodigo() {
        return "A" + (++correlativo);
    }

    private Pedido empanada(Cliente cliente, int cantidad, TipoMasa masa) {
        return new Empanada(siguienteCodigo(), "Empanadas", cantidad, Modalidad.LOCAL, cliente,
                masa, Relleno.PINO_CARNE);
    }

    private Pedido plato(Cliente cliente, int cantidad, Agregado agregado) {
        return new PlatoCarta(siguienteCodigo(), "Plato", cantidad, Modalidad.LOCAL, cliente,
                PreparacionBase.HUMITAS, agregado);
    }

    private Pedido postre(Cliente cliente, int cantidad, TamanoPorcion tamano) {
        return new PostreCasero(siguienteCodigo(), "Postre", cantidad, Modalidad.LOCAL, cliente,
                VariedadPostre.LECHE_ASADA, tamano);
    }

    /** Sustituye a MySQL: guarda los pedidos en una lista y numera los clientes nuevos. */
    private static class RepositorioEnMemoria implements PedidoRepository {
        private final List<Pedido> pedidos = new ArrayList<>();
        private int ultimoIdCliente;

        @Override
        public void guardar(Pedido pedido) {
            if (pedido.getCliente().getId() == 0) {
                pedido.getCliente().setId(++ultimoIdCliente);
            }
            pedidos.add(pedido);
        }

        @Override
        public List<Pedido> listarTodos() {
            return List.copyOf(pedidos);
        }

        @Override
        public Optional<Cliente> buscarCliente(String nombreCompleto, int numeroMesa) {
            return pedidos.stream()
                    .map(Pedido::getCliente)
                    .filter(c -> c.getNombreCompleto().equalsIgnoreCase(nombreCompleto)
                            && c.getNumeroMesa() == numeroMesa)
                    .findFirst();
        }

        @Override
        public boolean actualizarEstado(String codigoComanda, EstadoPedido estado) {
            // El servicio ya cambió el estado del mismo objeto que está en la lista.
            return pedidos.stream()
                    .anyMatch(p -> p.getCodigoComanda().equals(codigoComanda) && p.getEstado() == estado);
        }

        @Override
        public boolean eliminar(String codigoComanda) {
            return pedidos.removeIf(p -> p.getCodigoComanda().equals(codigoComanda));
        }
    }
}
