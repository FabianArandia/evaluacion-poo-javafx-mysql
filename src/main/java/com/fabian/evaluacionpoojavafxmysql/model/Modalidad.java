package com.fabian.evaluacionpoojavafxmysql.model;

public enum Modalidad {
    LOCAL("Para servir en el local"),
    LLEVAR("Para llevar");

    private final String etiqueta;

    Modalidad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
