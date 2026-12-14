package org.example.motorsur.repository;

import org.example.motorsur.dao.VehiculoDao;
import org.example.motorsur.model.Propietario;
import org.example.motorsur.model.Vehiculo;
import java.sql.SQLException;
import java.util.List;

public class VehiculoRepository {
    private final VehiculoDao dao;

    public VehiculoRepository(VehiculoDao dao) {
        this.dao = dao;
    }

    public List<Vehiculo> obtenerTodos() throws SQLException {
        return dao.listarTodos();
    }

    public List<Propietario> obtenerPropietarios() throws SQLException {
        return dao.listarPropietarios();
    }

    public Propietario asegurarPropietario(Propietario p) throws SQLException {
        return dao.buscarOInsertarPropietario(p);
    }

    public boolean registrar(Vehiculo v) throws SQLException {
        if (dao.existePatente(v.getPatente())) {
            throw new IllegalArgumentException("Ya existe un vehiculo con la patente " + v.getPatente());
        }
        return dao.insertar(v);
    }

    public boolean actualizar(Vehiculo v) throws SQLException {
        return dao.actualizar(v);
    }

    public boolean eliminar(int idVehiculo) throws SQLException {
        return dao.eliminar(idVehiculo);
    }

    // Regla R4: 10% de descuento si el propietario tiene 3 o mas vehiculos registrados
    public boolean aplicaDescuentoR4(Vehiculo v, List<Vehiculo> todos) {
        if (v == null || v.getPropietario() == null) return false;
        long count = todos.stream()
                .filter(x -> x.getPropietario().getId() == v.getPropietario().getId())
                .count();
        return count >= 3;
    }

    public double calcularCostoFinal(Vehiculo v, List<Vehiculo> todos) {
        return v.calcularCostoMantencion(aplicaDescuentoR4(v, todos));
    }
}
