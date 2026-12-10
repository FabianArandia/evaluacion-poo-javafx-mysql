package com.fabian.evaluacionpoojavafxmysql.exception;

/** Falla al acceder a la base de datos. */
public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
