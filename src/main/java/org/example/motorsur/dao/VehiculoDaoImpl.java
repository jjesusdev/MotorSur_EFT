package org.example.motorsur.dao;

import org.example.motorsur.db.ConexionDB;
import org.example.motorsur.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDaoImpl implements VehiculoDao {

    @Override
    public List<Vehiculo> listarTodos() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT v.*, p.rut, p.nombre_completo, p.telefono " +
                     "FROM vehiculos v " +
                     "INNER JOIN propietarios p ON v.id_propietario = p.id_propietario " +
                     "ORDER BY v.id_vehiculo DESC";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Propietario prop = new Propietario(
                    rs.getInt("id_propietario"),
                    rs.getString("rut"),
                    rs.getString("nombre_completo"),
                    rs.getString("telefono")
                );
                String tipo = rs.getString("tipo_vehiculo");
                Vehiculo v;
                if ("AUTO".equalsIgnoreCase(tipo)) {
                    v = new Auto(
                        rs.getInt("id_vehiculo"),
                        rs.getString("patente"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("anio"),
                        rs.getInt("kilometraje"),
                        rs.getString("estado"),
                        prop,
                        rs.getInt("puertas"),
                        rs.getString("combustible")
                    );
                } else if ("MOTO".equalsIgnoreCase(tipo)) {
                    v = new Moto(
                        rs.getInt("id_vehiculo"),
                        rs.getString("patente"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("anio"),
                        rs.getInt("kilometraje"),
                        rs.getString("estado"),
                        prop,
                        rs.getInt("cilindrada"),
                        rs.getString("tipo_uso")
                    );
                } else {
                    v = new Camion(
                        rs.getInt("id_vehiculo"),
                        rs.getString("patente"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("anio"),
                        rs.getInt("kilometraje"),
                        rs.getString("estado"),
                        prop,
                        rs.getDouble("capacidad_toneladas"),
                        rs.getInt("ejes")
                    );
                }
                lista.add(v);
            }
        }
        return lista;
    }

    @Override
    public List<Propietario> listarPropietarios() throws SQLException {
        List<Propietario> lista = new ArrayList<>();
        String sql = "SELECT * FROM propietarios ORDER BY nombre_completo";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Propietario(
                    rs.getInt("id_propietario"),
                    rs.getString("rut"),
                    rs.getString("nombre_completo"),
                    rs.getString("telefono")
                ));
            }
        }
        return lista;
    }

    @Override
    public Propietario buscarOInsertarPropietario(Propietario p) throws SQLException {
        String sqlBuscar = "SELECT * FROM propietarios WHERE rut = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqlBuscar)) {
            ps.setString(1, p.getRut());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Propietario(
                        rs.getInt("id_propietario"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                    );
                }
            }
            String sqlIns = "INSERT INTO propietarios (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
            try (PreparedStatement psIns = conn.prepareStatement(sqlIns, Statement.RETURN_GENERATED_KEYS)) {
                psIns.setString(1, p.getRut());
                psIns.setString(2, p.getNombreCompleto());
                psIns.setString(3, p.getTelefono());
                psIns.executeUpdate();
                try (ResultSet keys = psIns.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setId(keys.getInt(1));
                    }
                }
            }
        }
        return p;
    }

    @Override
    public boolean insertar(Vehiculo v) throws SQLException {
        String sql = "INSERT INTO vehiculos (id_propietario, patente, tipo_vehiculo, marca, modelo, anio, kilometraje, estado, " +
                     "puertas, combustible, cilindrada, tipo_uso, capacidad_toneladas, ejes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            llenarParametros(ps, v);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Vehiculo v) throws SQLException {
        String sql = "UPDATE vehiculos SET id_propietario=?, tipo_vehiculo=?, marca=?, modelo=?, anio=?, kilometraje=?, estado=?, " +
                     "puertas=?, combustible=?, cilindrada=?, tipo_uso=?, capacidad_toneladas=?, ejes=? " +
                     "WHERE id_vehiculo=?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, v.getPropietario().getId());
            ps.setString(2, v.getTipo());
            ps.setString(3, v.getMarca());
            ps.setString(4, v.getModelo());
            ps.setInt(5, v.getAnio());
            ps.setInt(6, v.getKilometraje());
            ps.setString(7, v.getEstado());

            setCamposEspecificos(ps, v, 8);
            ps.setInt(14, v.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idVehiculo) throws SQLException {
        String sql = "DELETE FROM vehiculos WHERE id_vehiculo = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVehiculo);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean existePatente(String patente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM vehiculos WHERE patente = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patente.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void llenarParametros(PreparedStatement ps, Vehiculo v) throws SQLException {
        ps.setInt(1, v.getPropietario().getId());
        ps.setString(2, v.getPatente());
        ps.setString(3, v.getTipo());
        ps.setString(4, v.getMarca());
        ps.setString(5, v.getModelo());
        ps.setInt(6, v.getAnio());
        ps.setInt(7, v.getKilometraje());
        ps.setString(8, v.getEstado());
        setCamposEspecificos(ps, v, 9);
    }

    private void setCamposEspecificos(PreparedStatement ps, Vehiculo v, int start) throws SQLException {
        if (v instanceof Auto a) {
            ps.setInt(start, a.getPuertas());
            ps.setString(start + 1, a.getCombustible());
            ps.setNull(start + 2, Types.INTEGER);
            ps.setNull(start + 3, Types.VARCHAR);
            ps.setNull(start + 4, Types.DECIMAL);
            ps.setNull(start + 5, Types.INTEGER);
        } else if (v instanceof Moto m) {
            ps.setNull(start, Types.INTEGER);
            ps.setNull(start + 1, Types.VARCHAR);
            ps.setInt(start + 2, m.getCilindrada());
            ps.setString(start + 3, m.getTipoUso());
            ps.setNull(start + 4, Types.DECIMAL);
            ps.setNull(start + 5, Types.INTEGER);
        } else if (v instanceof Camion c) {
            ps.setNull(start, Types.INTEGER);
            ps.setNull(start + 1, Types.VARCHAR);
            ps.setNull(start + 2, Types.INTEGER);
            ps.setNull(start + 3, Types.VARCHAR);
            ps.setDouble(start + 4, c.getCapacidadToneladas());
            ps.setInt(start + 5, c.getEjes());
        }
    }
}
