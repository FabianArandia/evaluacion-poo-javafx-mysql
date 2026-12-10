package com.fabian.evaluacionpoojavafxmysql.model;

public enum TipoPedido {
    EMPANADA("Empanada"),
    PLATO_CARTA("Plato a la carta"),
    POSTRE_CASERO("Postre casero");

    private final String etiqueta;

    TipoPedido(String etiqueta) {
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
