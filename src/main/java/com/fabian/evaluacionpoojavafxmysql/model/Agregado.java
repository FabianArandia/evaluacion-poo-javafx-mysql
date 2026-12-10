package com.fabian.evaluacionpoojavafxmysql.model;

public enum Agregado {
    ENSALADA_CHILENA("Ensalada chilena"),
    PAPAS_COCIDAS("Papas cocidas"),
    SIN_AGREGADO("Sin agregado");

    private final String etiqueta;

    Agregado(String etiqueta) {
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
