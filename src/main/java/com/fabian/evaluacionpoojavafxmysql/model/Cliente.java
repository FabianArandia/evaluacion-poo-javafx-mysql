package com.fabian.evaluacionpoojavafxmysql.model;

public class Cliente {
    private int id; // 0 mientras no se haya guardado en la base de datos
    private final String nombreCompleto;
    private final int numeroMesa;

    public Cliente(String nombreCompleto, int numeroMesa) {
        this.nombreCompleto = Validaciones.texto(nombreCompleto, 100, "nombre del cliente");
        this.numeroMesa = Validaciones.rango(numeroMesa, 1, 25, "número de mesa");
    }

    public Cliente(int id, String nombreCompleto, int numeroMesa) {
        this(nombreCompleto, numeroMesa);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (mesa " + numeroMesa + ")";
    }
}
