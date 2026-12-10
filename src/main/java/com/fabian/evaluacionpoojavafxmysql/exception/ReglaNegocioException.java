package com.fabian.evaluacionpoojavafxmysql.exception;

/** Dato inválido o regla de negocio incumplida. El mensaje se puede mostrar al usuario. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
