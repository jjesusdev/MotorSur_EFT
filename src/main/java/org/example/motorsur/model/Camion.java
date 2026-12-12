package org.example.motorsur.model;

public class Camion extends Vehiculo {
    private double capacidadToneladas;
    private int ejes;

    public Camion() {}

    public Camion(int id, String patente, String marca, String modelo, int anio, int kilometraje,
                  String estado, Propietario propietario, double capacidadToneladas, int ejes) {
        super(id, patente, marca, modelo, anio, kilometraje, estado, propietario);
        setCapacidadToneladas(capacidadToneladas);
        setEjes(ejes);
    }

    public double getCapacidadToneladas() { return capacidadToneladas; }
    public void setCapacidadToneladas(double capacidadToneladas) {
        if (capacidadToneladas <= 0 || capacidadToneladas > 45) {
            throw new IllegalArgumentException("La capacidad de carga debe ser mayor a 0 y hasta 45 toneladas.");
        }
        this.capacidadToneladas = capacidadToneladas;
    }

    public int getEjes() { return ejes; }
    public void setEjes(int ejes) {
        if (ejes < 2 || ejes > 9) {
            throw new IllegalArgumentException("La cantidad de ejes debe ser entre 2 y 9.");
        }
        this.ejes = ejes;
    }

    @Override
    public String getTipo() {
        return "CAMION";
    }

    @Override
    public double calcularCostoMantencion() {
        return 80000 + (15000 * ejes);
    }

    @Override
    public String obtenerResumenTecnico() {
        return capacidadToneladas + " ton, " + ejes + " ejes";
    }
}
