package com.fabian.evaluacionpoojavafxmysql.model;

public enum PreparacionBase {
    PASTEL_CHOCLO("Pastel de choclo"),
    HUMITAS("Humitas"),
    PLATEADA_HORNO("Plateada al horno"),
    COSTILLAR("Costillar");

    private final String etiqueta;

    PreparacionBase(String etiqueta) {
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
