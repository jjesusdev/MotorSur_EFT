package org.example.motorsur.model;

public class Auto extends Vehiculo {
    private int puertas;
    private String combustible;

    public Auto() {}

    public Auto(int id, String patente, String marca, String modelo, int anio, int kilometraje,
                String estado, Propietario propietario, int puertas, String combustible) {
        super(id, patente, marca, modelo, anio, kilometraje, estado, propietario);
        setPuertas(puertas);
        setCombustible(combustible);
    }

    public int getPuertas() { return puertas; }
    public void setPuertas(int puertas) {
        if (puertas < 2 || puertas > 5) {
            throw new IllegalArgumentException("Las puertas deben ser entre 2 y 5.");
        }
        this.puertas = puertas;
    }

    public String getCombustible() { return combustible; }
    public void setCombustible(String combustible) {
        if (combustible == null || combustible.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el tipo de combustible.");
        }
        this.combustible = combustible;
    }

    @Override
    public String getTipo() {
        return "AUTO";
    }

    @Override
    public double calcularCostoMantencion() {
        double base = 45000;
        if ("Diesel".equalsIgnoreCase(combustible)) {
            return base + 12000;
        }
        if ("Electrico".equalsIgnoreCase(combustible)) {
            return base - 10000;
        }
        return base;
    }

    @Override
    public String obtenerResumenTecnico() {
        return puertas + " puertas, " + combustible;
    }
}
