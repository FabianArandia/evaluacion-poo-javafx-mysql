package com.fabian.evaluacionpoojavafxmysql.model;

public class Empanada extends Pedido {
    private static final int PRECIO_BASE = 2500;
    private static final int RECARGO = 500;

    private final TipoMasa tipoMasa;
    private final Relleno relleno;

    public Empanada(String codigoComanda, String nombrePreparacion, int cantidad, Modalidad modalidad,
                    Cliente cliente, TipoMasa tipoMasa, Relleno relleno) {
        super(codigoComanda, nombrePreparacion, cantidad, modalidad, cliente);
        this.tipoMasa = Validaciones.requerido(tipoMasa, "tipo de masa");
        this.relleno = Validaciones.requerido(relleno, "relleno");
    }

    public Empanada(String codigoComanda, String nombrePreparacion, int cantidad, Modalidad modalidad,
                    Cliente cliente, EstadoPedido estado, TipoMasa tipoMasa, Relleno relleno) {
        super(codigoComanda, nombrePreparacion, cantidad, modalidad, cliente, estado);
        this.tipoMasa = Validaciones.requerido(tipoMasa, "tipo de masa");
        this.relleno = Validaciones.requerido(relleno, "relleno");
    }

    @Override
    public int calcularTotal() {
        return getCantidad() * (PRECIO_BASE + (tipoMasa == TipoMasa.HOJA ? RECARGO : 0));
    }

    @Override
    public TipoPedido getTipo() {
        return TipoPedido.EMPANADA;
    }

    @Override
    public String getDetalle() {
        return "Masa: " + tipoMasa.getEtiqueta() + ", relleno: " + relleno.getEtiqueta();
    }

    public TipoMasa getTipoMasa() {
        return tipoMasa;
    }

    public Relleno getRelleno() {
        return relleno;
    }
}
