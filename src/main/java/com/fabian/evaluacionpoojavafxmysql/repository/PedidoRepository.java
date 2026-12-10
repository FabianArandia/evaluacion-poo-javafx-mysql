package com.fabian.evaluacionpoojavafxmysql.repository;

import com.fabian.evaluacionpoojavafxmysql.model.Cliente;
import com.fabian.evaluacionpoojavafxmysql.model.EstadoPedido;
import com.fabian.evaluacionpoojavafxmysql.model.Pedido;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository {
    void guardar(Pedido pedido);

    List<Pedido> listarTodos();

    Optional<Cliente> buscarCliente(String nombreCompleto, int numeroMesa);

    boolean actualizarEstado(String codigoComanda, EstadoPedido estado);

    boolean eliminar(String codigoComanda);
}
