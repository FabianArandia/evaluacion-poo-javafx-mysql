package com.fabian.evaluacionpoojavafxmysql.model;

import java.util.Optional;

public enum EstadoPedido {
    INGRESADO("Ingresado"),
    EN_COCINA("En cocina"),
    LISTO_PARA_SERVIR("Listo para servir"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public Optional<EstadoPedido> siguiente() {
        return switch (this) {
            case INGRESADO -> Optional.of(EN_COCINA);
            case EN_COCINA -> Optional.of(LISTO_PARA_SERVIR);
            case LISTO_PARA_SERVIR -> Optional.of(ENTREGADO);
            case ENTREGADO -> Optional.empty();
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
