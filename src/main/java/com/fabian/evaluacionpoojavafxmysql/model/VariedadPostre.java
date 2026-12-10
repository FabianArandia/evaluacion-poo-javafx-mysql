package com.fabian.evaluacionpoojavafxmysql.model;

public enum VariedadPostre {
    MOTE_HUESILLOS("Mote con huesillos"),
    LECHE_ASADA("Leche asada"),
    SOPAIPILLAS_PASADAS("Sopaipillas pasadas");

    private final String etiqueta;

    VariedadPostre(String etiqueta) {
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
