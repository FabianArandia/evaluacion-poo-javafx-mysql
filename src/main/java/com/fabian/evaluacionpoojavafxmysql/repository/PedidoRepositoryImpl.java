package com.fabian.evaluacionpoojavafxmysql.repository;

import com.fabian.evaluacionpoojavafxmysql.dao.ClienteDAO;
import com.fabian.evaluacionpoojavafxmysql.dao.PedidoDAO;
import com.fabian.evaluacionpoojavafxmysql.model.Cliente;
import com.fabian.evaluacionpoojavafxmysql.model.EstadoPedido;
import com.fabian.evaluacionpoojavafxmysql.model.Pedido;

import java.util.List;
import java.util.Optional;

public class PedidoRepositoryImpl implements PedidoRepository {
    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;

    public PedidoRepositoryImpl(PedidoDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO = clienteDAO;
    }

    @Override
    public void guardar(Pedido pedido) {
        pedidoDAO.insertar(pedido);
    }

    @Override
    public List<Pedido> listarTodos() {
        return pedidoDAO.listarTodos();
    }

    @Override
    public Optional<Cliente> buscarCliente(String nombreCompleto, int numeroMesa) {
        return clienteDAO.buscarPorNombreYMesa(nombreCompleto, numeroMesa);
    }

    @Override
    public boolean actualizarEstado(String codigoComanda, EstadoPedido estado) {
        return pedidoDAO.actualizarEstado(codigoComanda, estado);
    }

    @Override
    public boolean eliminar(String codigoComanda) {
        return pedidoDAO.eliminar(codigoComanda);
    }
}
