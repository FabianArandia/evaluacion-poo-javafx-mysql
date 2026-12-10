package com.fabian.evaluacionpoojavafxmysql.model;

import com.fabian.evaluacionpoojavafxmysql.exception.ReglaNegocioException;

/** Validaciones compartidas por las clases del modelo. */
final class Validaciones {
    private Validaciones() {
    }

    static String texto(String valor, int largoMaximo, String campo) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            throw new ReglaNegocioException("El campo " + campo + " es obligatorio.");
        }
        if (limpio.length() > largoMaximo) {
            throw new ReglaNegocioException(
                    "El campo " + campo + " admite máximo " + largoMaximo + " caracteres.");
        }
        return limpio;
    }

    static int rango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new ReglaNegocioException(
                    "El campo " + campo + " debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    static <T> T requerido(T valor, String campo) {
        if (valor == null) {
            throw new ReglaNegocioException("El campo " + campo + " es obligatorio.");
        }
        return valor;
    }
}
