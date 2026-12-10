package com.fabian.evaluacionpoojavafxmysql.model;

public enum Relleno {
    PINO_CARNE("Pino de carne"),
    QUESO_CAMARON("Queso camarón"),
    NAPOLITANA("Napolitana"),
    VEGETARIANA("Vegetariana");

    private final String etiqueta;

    Relleno(String etiqueta) {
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
