package com.fabian.evaluacionpoojavafxmysql.dao;

import com.fabian.evaluacionpoojavafxmysql.model.Cliente;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public interface ClienteDAO {
    Optional<Cliente> buscarPorNombreYMesa(String nombreCompleto, int numeroMesa);

    /**
     * Inserta el cliente dentro de la transacción de la conexión recibida y le asigna su id.
     * No confirma ni cierra la conexión.
     */
    void insertar(Connection conexion, Cliente cliente) throws SQLException;
}
