package org.example.motorsur.model;

public class Moto extends Vehiculo {
    private int cilindrada;
    private String tipoUso;

    public Moto() {}

    public Moto(int id, String patente, String marca, String modelo, int anio, int kilometraje,
                String estado, Propietario propietario, int cilindrada, String tipoUso) {
        super(id, patente, marca, modelo, anio, kilometraje, estado, propietario);
        setCilindrada(cilindrada);
        setTipoUso(tipoUso);
    }

    public int getCilindrada() { return cilindrada; }
    public void setCilindrada(int cilindrada) {
        if (cilindrada < 50 || cilindrada > 2000) {
            throw new IllegalArgumentException("La cilindrada debe estar entre 50 y 2000 cc.");
        }
        this.cilindrada = cilindrada;
    }

    public String getTipoUso() { return tipoUso; }
    public void setTipoUso(String tipoUso) {
        if (tipoUso == null || tipoUso.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el tipo de uso de la moto.");
        }
        this.tipoUso = tipoUso;
    }

    @Override
    public String getTipo() {
        return "MOTO";
    }

    @Override
    public double calcularCostoMantencion() {
        double base = 28000;
        if (cilindrada > 250) {
            return base + 7000;
        }
        return base;
    }

    @Override
    public String obtenerResumenTecnico() {
        return cilindrada + " cc, " + tipoUso;
    }
}
