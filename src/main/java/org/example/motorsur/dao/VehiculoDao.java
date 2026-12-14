package org.example.motorsur.dao;

import org.example.motorsur.model.Propietario;
import org.example.motorsur.model.Vehiculo;
import java.sql.SQLException;
import java.util.List;

public interface VehiculoDao {
    List<Vehiculo> listarTodos() throws SQLException;
    List<Propietario> listarPropietarios() throws SQLException;
    Propietario buscarOInsertarPropietario(Propietario propietario) throws SQLException;
    boolean insertar(Vehiculo vehiculo) throws SQLException;
    boolean actualizar(Vehiculo vehiculo) throws SQLException;
    boolean eliminar(int idVehiculo) throws SQLException;
    boolean existePatente(String patente) throws SQLException;
}
