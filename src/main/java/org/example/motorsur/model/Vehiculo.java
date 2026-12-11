package org.example.motorsur.model;

import java.time.Year;

public abstract class Vehiculo implements Mantenible {
    private int id;
    private String patente;
    private String marca;
    private String modelo;
    private int anio;
    private int kilometraje;
    private String estado;
    private Propietario propietario;

    public Vehiculo() {}

    public Vehiculo(int id, String patente, String marca, String modelo, int anio, int kilometraje, String estado, Propietario propietario) {
        this.id = id;
        setPatente(patente);
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
        setKilometraje(kilometraje);
        setEstado(estado);
        setPropietario(propietario);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPatente() { return patente; }
    public void setPatente(String patente) {
        if (patente == null || patente.trim().isEmpty()) {
            throw new IllegalArgumentException("La patente es obligatoria.");
        }
        this.patente = patente.trim().toUpperCase();
    }

    public String getMarca() { return marca; }
    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnio() { return anio; }
    public void setAnio(int anio) {
        int actual = Year.now().getValue();
        if (anio < 1980 || anio > actual) {
            throw new IllegalArgumentException("El anio debe estar entre 1980 y " + actual + ".");
        }
        this.anio = anio;
    }

    public int getKilometraje() { return kilometraje; }
    public void setKilometraje(int kilometraje) {
        if (kilometraje < 0) {
            throw new IllegalArgumentException("El kilometraje no puede ser negativo.");
        }
        this.kilometraje = kilometraje;
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        this.estado = estado;
    }

    public Propietario getPropietario() { return propietario; }
    public void setPropietario(Propietario propietario) {
        if (propietario == null) {
            throw new IllegalArgumentException("Debe asociar un propietario al vehiculo.");
        }
        this.propietario = propietario;
    }

    public abstract String getTipo();

    public double calcularCostoMantencion(boolean aplicarDescuento) {
        double base = calcularCostoMantencion();
        return aplicarDescuento ? base * 0.90 : base;
    }
}
