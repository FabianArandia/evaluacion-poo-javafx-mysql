package com.fabian.evaluacionpoojavafxmysql.model;

public class PlatoCarta extends Pedido {
    private static final int PRECIO_BASE = 10000;
    private static final int RECARGO = 2000;

    private final PreparacionBase preparacionBase;
    private final Agregado agregado;

    public PlatoCarta(String codigoComanda, String nombrePreparacion, int cantidad, Modalidad modalidad,
                      Cliente cliente, PreparacionBase preparacionBase, Agregado agregado) {
        super(codigoComanda, nombrePreparacion, cantidad, modalidad, cliente);
        this.preparacionBase = Validaciones.requerido(preparacionBase, "preparación base");
        this.agregado = Validaciones.requerido(agregado, "agregado");
    }

    public PlatoCarta(String codigoComanda, String nombrePreparacion, int cantidad, Modalidad modalidad,
                      Cliente cliente, EstadoPedido estado, PreparacionBase preparacionBase, Agregado agregado) {
        super(codigoComanda, nombrePreparacion, cantidad, modalidad, cliente, estado);
        this.preparacionBase = Validaciones.requerido(preparacionBase, "preparación base");
        this.agregado = Validaciones.requerido(agregado, "agregado");
    }

    @Override
    public int calcularTotal() {
        return getCantidad() * (PRECIO_BASE + (agregado != Agregado.SIN_AGREGADO ? RECARGO : 0));
    }

    @Override
    public TipoPedido getTipo() {
        return TipoPedido.PLATO_CARTA;
    }

    @Override
    public String getDetalle() {
        return "Base: " + preparacionBase.getEtiqueta() + ", agregado: " + agregado.getEtiqueta();
    }

    public PreparacionBase getPreparacionBase() {
        return preparacionBase;
    }

    public Agregado getAgregado() {
        return agregado;
    }
}
