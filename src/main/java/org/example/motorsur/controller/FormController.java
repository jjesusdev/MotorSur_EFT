package org.example.motorsur.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.motorsur.model.*;
import org.example.motorsur.repository.VehiculoRepository;

import java.sql.SQLException;

public class FormController {
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtPatente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtKilometraje;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private TextField txtRutProp;
    @FXML private TextField txtNombreProp;
    @FXML private TextField txtTelefonoProp;

    @FXML private TextField txtPuertas;
    @FXML private ComboBox<String> cmbCombustible;
    @FXML private TextField txtCilindrada;
    @FXML private ComboBox<String> cmbTipoUso;
    @FXML private TextField txtCapacidad;
    @FXML private TextField txtEjes;

    private VehiculoRepository repository;
    private Vehiculo vehiculoEditar;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("AUTO", "MOTO", "CAMION");
        cmbEstado.getItems().addAll("Recibido", "En reparacion", "Listo", "Entregado");
        cmbCombustible.getItems().addAll("Bencina", "Diesel", "Electrico");
        cmbTipoUso.getItems().addAll("Urbana", "Deportiva", "Todoterreno");

        cmbTipo.valueProperty().addListener((obs, o, n) -> actualizarCamposPorTipo(n));
        cmbTipo.getSelectionModel().selectFirst();
        cmbEstado.getSelectionModel().selectFirst();
    }

    public void inicializarDatos(VehiculoRepository repository, Vehiculo vehiculoEditar) {
        this.repository = repository;
        this.vehiculoEditar = vehiculoEditar;

        if (vehiculoEditar != null) {
            txtPatente.setText(vehiculoEditar.getPatente());
            txtPatente.setDisable(true);
            cmbTipo.setValue(vehiculoEditar.getTipo());
            cmbTipo.setDisable(true);
            txtMarca.setText(vehiculoEditar.getMarca());
            txtModelo.setText(vehiculoEditar.getModelo());
            txtAnio.setText(String.valueOf(vehiculoEditar.getAnio()));
            txtKilometraje.setText(String.valueOf(vehiculoEditar.getKilometraje()));
            cmbEstado.setValue(vehiculoEditar.getEstado());

            Propietario p = vehiculoEditar.getPropietario();
            txtRutProp.setText(p.getRut());
            txtNombreProp.setText(p.getNombreCompleto());
            txtTelefonoProp.setText(p.getTelefono());

            if (vehiculoEditar instanceof Auto a) {
                txtPuertas.setText(String.valueOf(a.getPuertas()));
                cmbCombustible.setValue(a.getCombustible());
            } else if (vehiculoEditar instanceof Moto m) {
                txtCilindrada.setText(String.valueOf(m.getCilindrada()));
                cmbTipoUso.setValue(m.getTipoUso());
            } else if (vehiculoEditar instanceof Camion c) {
                txtCapacidad.setText(String.valueOf(c.getCapacidadToneladas()));
                txtEjes.setText(String.valueOf(c.getEjes()));
            }
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esAuto = "AUTO".equals(tipo);
        boolean esMoto = "MOTO".equals(tipo);
        boolean esCamion = "CAMION".equals(tipo);

        txtPuertas.setDisable(!esAuto);
        cmbCombustible.setDisable(!esAuto);
        txtCilindrada.setDisable(!esMoto);
        cmbTipoUso.setDisable(!esMoto);
        txtCapacidad.setDisable(!esCamion);
        txtEjes.setDisable(!esCamion);
    }

    @FXML
    public void guardar() {
        try {
            String patente = txtPatente.getText().trim().toUpperCase();
            String tipo = cmbTipo.getValue();
            validarFormatoPatente(patente, tipo);

            Propietario prop = new Propietario(0, txtRutProp.getText(), txtNombreProp.getText(), txtTelefonoProp.getText());
            prop = repository.asegurarPropietario(prop);

            int anio = Integer.parseInt(txtAnio.getText().trim());
            int km = Integer.parseInt(txtKilometraje.getText().trim());
            String estado = cmbEstado.getValue();
            int id = vehiculoEditar == null ? 0 : vehiculoEditar.getId();

            Vehiculo v;
            if ("AUTO".equals(tipo)) {
                int puertas = Integer.parseInt(txtPuertas.getText().trim());
                v = new Auto(id, patente, txtMarca.getText(), txtModelo.getText(), anio, km, estado, prop, puertas, cmbCombustible.getValue());
            } else if ("MOTO".equals(tipo)) {
                int cc = Integer.parseInt(txtCilindrada.getText().trim());
                v = new Moto(id, patente, txtMarca.getText(), txtModelo.getText(), anio, km, estado, prop, cc, cmbTipoUso.getValue());
            } else {
                double cap = Double.parseDouble(txtCapacidad.getText().trim());
                int ejes = Integer.parseInt(txtEjes.getText().trim());
                v = new Camion(id, patente, txtMarca.getText(), txtModelo.getText(), anio, km, estado, prop, cap, ejes);
            }

            if (vehiculoEditar == null) {
                repository.registrar(v);
            } else {
                repository.actualizar(v);
            }

            guardado = true;
            cerrar();
        } catch (IllegalArgumentException e) {
            mostrarError("Validacion: " + e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        } catch (Exception e) {
            mostrarError("Revise que los campos numericos sean validos.");
        }
    }

    private void validarFormatoPatente(String patente, String tipo) {
        boolean valida;
        if ("MOTO".equals(tipo)) {
            valida = patente.matches("[A-Z]{3}\\d{2}");
        } else {
            valida = patente.matches("[A-Z]{4}\\d{2}") || patente.matches("[A-Z]{2}\\d{4}");
        }
        if (!valida) {
            throw new IllegalArgumentException("Formato de patente invalido para " + tipo + ".");
        }
    }

    @FXML
    public void cerrar() {
        Stage stage = (Stage) txtPatente.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void mostrarError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
