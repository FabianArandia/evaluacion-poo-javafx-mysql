package com.fabian.evaluacionpoojavafxmysql.dao;

import com.fabian.evaluacionpoojavafxmysql.model.EstadoPedido;
import com.fabian.evaluacionpoojavafxmysql.model.Pedido;

import java.util.List;

public interface PedidoDAO {
    /** Guarda el pedido y, si su cliente aún no tiene id, también el cliente. Todo o nada. */
    void insertar(Pedido pedido);

    List<Pedido> listarTodos();

    /** @return false si no existe un pedido con ese código. */
    boolean actualizarEstado(String codigoComanda, EstadoPedido estado);

    /** @return false si no existe un pedido con ese código. */
    boolean eliminar(String codigoComanda);
}
