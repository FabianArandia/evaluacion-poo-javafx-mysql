package com.fabian.evaluacionpoojavafxmysql.model;

public enum TamanoPorcion {
    NORMAL("Normal"),
    GRANDE("Grande");

    private final String etiqueta;

    TamanoPorcion(String etiqueta) {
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
