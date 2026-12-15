package org.example.motorsur.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.motorsur.HelloApplication;
import org.example.motorsur.dao.VehiculoDaoImpl;
import org.example.motorsur.model.Vehiculo;
import org.example.motorsur.repository.VehiculoRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class MainController {
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Vehiculo> tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colMarcaModelo;
    @FXML private TableColumn<Vehiculo, String> colPropietario;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, String> colCosto;
    @FXML private Label lblResumen;

    private VehiculoRepository repository;
    private ObservableList<Vehiculo> listaBase;
    private FilteredList<Vehiculo> listaFiltrada;

    @FXML
    public void initialize() {
        repository = new VehiculoRepository(new VehiculoDaoImpl());
        listaBase = FXCollections.observableArrayList();
        listaFiltrada = new FilteredList<>(listaBase, p -> true);
        tablaVehiculos.setItems(listaFiltrada);

        colPatente.setCellValueFactory(new PropertyValueFactory<>("patente"));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        colMarcaModelo.setCellValueFactory(cell ->
            new SimpleStringProperty(cell.getValue().getMarca() + " " + cell.getValue().getModelo()));
        colPropietario.setCellValueFactory(cell ->
            new SimpleStringProperty(cell.getValue().getPropietario().getNombreCompleto()));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCosto.setCellValueFactory(cell -> {
            double finalCosto = repository.calcularCostoFinal(cell.getValue(), listaBase);
            String desc = repository.aplicaDescuentoR4(cell.getValue(), listaBase) ? " (-10%)" : "";
            return new SimpleStringProperty(String.format("$%,.0f%s", finalCosto, desc));
        });

        cmbFiltroTipo.getItems().addAll("Todos", "AUTO", "MOTO", "CAMION");
        cmbFiltroTipo.getSelectionModel().selectFirst();

        txtBuscar.textProperty().addListener((obs, o, n) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, o, n) -> aplicarFiltros());

        cargarDatos();
    }

    private void cargarDatos() {
        try {
            listaBase.setAll(repository.obtenerTodos());
            actualizarResumen();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error BD", "No se pudo conectar a MySQL: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSel = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(v -> {
            boolean coincideTipo = "Todos".equals(tipoSel) || tipoSel == null || v.getTipo().equalsIgnoreCase(tipoSel);
            boolean coincideTexto = texto.isEmpty()
                    || v.getPatente().toLowerCase().contains(texto)
                    || v.getPropietario().getNombreCompleto().toLowerCase().contains(texto)
                    || v.getPropietario().getRut().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
        actualizarResumen();
    }

    private void actualizarResumen() {
        double total = 0;
        for (Vehiculo v : listaFiltrada) {
            total += repository.calcularCostoFinal(v, listaBase);
        }
        lblResumen.setText(String.format("Vehiculos: %d | Total estimado: $%,.0f", listaFiltrada.size(), total));
    }

    @FXML
    public void abrirFormularioNuevo() {
        abrirFormulario(null);
    }

    @FXML
    public void abrirFormularioEditar() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion", "Seleccione un vehiculo para editar.");
            return;
        }
        abrirFormulario(sel);
    }

    private void abrirFormulario(Vehiculo vehiculo) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("form-view.fxml"));
            Scene scene = new Scene(loader.load(), 560, 520);
            scene.getStylesheets().add(HelloApplication.class.getResource("styles.css").toExternalForm());

            FormController controller = loader.getController();
            controller.inicializarDatos(repository, vehiculo);

            Stage stage = new Stage();
            stage.setTitle(vehiculo == null ? "Registrar Vehiculo" : "Editar Vehiculo");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isGuardado()) {
                cargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    public void eliminarSeleccionado() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion", "Seleccione un vehiculo para eliminar.");
            return;
        }
        Alert conf = new Alert(Alert.AlertType.CONFIRMATION, "Seguro que desea eliminar la patente " + sel.getPatente() + "?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> resp = conf.showAndWait();
        if (resp.isPresent() && resp.get() == ButtonType.YES) {
            try {
                if (repository.eliminar(sel.getId())) {
                    cargarDatos();
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error BD", "No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
