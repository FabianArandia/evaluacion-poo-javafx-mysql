package com.fabian.evaluacionpoojavafxmysql.model;

import com.fabian.evaluacionpoojavafxmysql.exception.ReglaNegocioException;

import java.util.regex.Pattern;

public abstract class Pedido {
    private static final Pattern FORMATO_CODIGO = Pattern.compile("^A[1-9][0-9]*$");
    private static final int LARGO_MAXIMO_CODIGO = 10;

    private final String codigoComanda;
    private final String nombrePreparacion;
    private final int cantidad;
    private final Modalidad modalidad;
    private final Cliente cliente;
    private EstadoPedido estado;

    /** Pedido nuevo: nace en estado INGRESADO. */
    protected Pedido(String codigoComanda, String nombrePreparacion, int cantidad,
                     Modalidad modalidad, Cliente cliente) {
        this(codigoComanda, nombrePreparacion, cantidad, modalidad, cliente, EstadoPedido.INGRESADO);
    }

    /** Reconstrucción de un pedido ya guardado en la base de datos. */
    protected Pedido(String codigoComanda, String nombrePreparacion, int cantidad,
                     Modalidad modalidad, Cliente cliente, EstadoPedido estado) {
        this.codigoComanda = validarCodigo(codigoComanda);
        this.nombrePreparacion = Validaciones.texto(nombrePreparacion, 100, "nombre de la preparación");
        this.cantidad = Validaciones.rango(cantidad, 1, 10, "cantidad");
        this.modalidad = Validaciones.requerido(modalidad, "modalidad");
        this.cliente = Validaciones.requerido(cliente, "cliente");
        this.estado = Validaciones.requerido(estado, "estado");
    }

    private static String validarCodigo(String codigo) {
        if (codigo == null || codigo.length() > LARGO_MAXIMO_CODIGO
                || !FORMATO_CODIGO.matcher(codigo).matches()) {
            throw new ReglaNegocioException(
                    "El código de comanda debe ser una A seguida de un número sin ceros a la izquierda "
                            + "(ej.: A1), con máximo " + LARGO_MAXIMO_CODIGO + " caracteres.");
        }
        return codigo;
    }

    /** Total en pesos chilenos. */
    public abstract int calcularTotal();

    public abstract TipoPedido getTipo();

    public abstract String getDetalle();

    public void avanzarEstado() {
        estado = estado.siguiente().orElseThrow(() -> new ReglaNegocioException(
                "El pedido " + codigoComanda + " ya fue entregado."));
    }

    public String getCodigoComanda() {
        return codigoComanda;
    }

    public String getNombrePreparacion() {
        return nombrePreparacion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }
}
