package com.fabian.evaluacionpoojavafxmysql.model;

public enum TipoMasa {
    TRADICIONAL("Tradicional"),
    HOJA("Hoja"),
    INTEGRAL("Integral");

    private final String etiqueta;

    TipoMasa(String etiqueta) {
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
