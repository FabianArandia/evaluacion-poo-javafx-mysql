package com.fabian.evaluacionpoojavafxmysql.model;

public class PostreCasero extends Pedido {
    private static final int PRECIO_BASE = 3000;
    private static final int RECARGO = 1000;

    private final VariedadPostre variedad;
    private final TamanoPorcion tamanoPorcion;

    public PostreCasero(String codigoComanda, String nombrePreparacion, int cantidad, Modalidad modalidad,
                        Cliente cliente, VariedadPostre variedad, TamanoPorcion tamanoPorcion) {
        super(codigoComanda, nombrePreparacion, cantidad, modalidad, cliente);
        this.variedad = Validaciones.requerido(variedad, "variedad");
        this.tamanoPorcion = Validaciones.requerido(tamanoPorcion, "tamaño de porción");
    }

    public PostreCasero(String codigoComanda, String nombrePreparacion, int cantidad, Modalidad modalidad,
                        Cliente cliente, EstadoPedido estado, VariedadPostre variedad, TamanoPorcion tamanoPorcion) {
        super(codigoComanda, nombrePreparacion, cantidad, modalidad, cliente, estado);
        this.variedad = Validaciones.requerido(variedad, "variedad");
        this.tamanoPorcion = Validaciones.requerido(tamanoPorcion, "tamaño de porción");
    }

    @Override
    public int calcularTotal() {
        return getCantidad() * (PRECIO_BASE + (tamanoPorcion == TamanoPorcion.GRANDE ? RECARGO : 0));
    }

    @Override
    public TipoPedido getTipo() {
        return TipoPedido.POSTRE_CASERO;
    }

    @Override
    public String getDetalle() {
        return "Variedad: " + variedad.getEtiqueta() + ", porción: " + tamanoPorcion.getEtiqueta();
    }

    public VariedadPostre getVariedad() {
        return variedad;
    }

    public TamanoPorcion getTamanoPorcion() {
        return tamanoPorcion;
    }
}
