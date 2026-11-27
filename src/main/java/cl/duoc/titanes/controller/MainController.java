package cl.duoc.titanes.controller;

import cl.duoc.titanes.dao.PersistenciaException;
import cl.duoc.titanes.dao.TitanDAO;
import cl.duoc.titanes.dao.TitanDAOImpl;
import cl.duoc.titanes.model.Supernatural;
import cl.duoc.titanes.model.Tecnologico;
import cl.duoc.titanes.model.Titan;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class MainController {

    // =====================================================================
    // EP3: asigna aquí tu implementación de TitanDAO
    //      (por ejemplo: = new TitanDAOImpl();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    //private final TitanDAO dao = null;
    private final TitanDAO dao = new TitanDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtAlias;
    @FXML private TextField txtEdad;
    @FXML private TextField txtEntrenamiento;
    @FXML private TextField txtOrigenPoder;
    @FXML private CheckBox chkControlEstable;
    @FXML private CheckBox chkPatrulla;
    @FXML private CheckBox chkVehiculo;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Titan> tabla;
    @FXML private TableColumn<Titan, Integer> colId;
    @FXML private TableColumn<Titan, String> colTipo;
    @FXML private TableColumn<Titan, String> colAlias;
    @FXML private TableColumn<Titan, Integer> colEdad;
    @FXML private TableColumn<Titan, Integer> colEntrenamiento;
    @FXML private TableColumn<Titan, String> colCosto;

    @FXML private Label lblMensaje;

    private Titan titanEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Supernatural.TIPO, Tecnologico.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colAlias.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAlias()));
        colEdad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEdad()));
        colEntrenamiento.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getNivelEntrenamiento()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoMantenimiento())));
        tabla.setPlaceholder(new Label("No hay titanes registrados en la Torre."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Titan titan;
        try {
            titan = crearTitanDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (titanEnEdicion == null) {
                dao.insertar(titan);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(titan) + " registrado correctamente.");
            } else {
                titan.setId(titanEnEdicion.getId());
                dao.actualizar(titan);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(titan) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Titan seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un titán de la tabla para editar.");
            return;
        }
        titanEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtAlias.setText(seleccionado.getAlias());
        txtEdad.setText(String.valueOf(seleccionado.getEdad()));
        txtEntrenamiento.setText(String.valueOf(seleccionado.getNivelEntrenamiento()));
        if (seleccionado instanceof Supernatural sup) {
            txtOrigenPoder.setText(sup.getOrigenPoder());
            chkControlEstable.setSelected(sup.isControlEstable());
            chkPatrulla.setSelected(sup.isDisponiblePatrulla());
        } else if (seleccionado instanceof Tecnologico tec) {
            chkVehiculo.setSelected(tec.isUsaVehiculoPropio());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtAlias.requestFocus();
        mostrarInfo("Editando a " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Titan seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un titán de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (titanEnEdicion != null && titanEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de TitanDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Titan crearTitanDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de titán.");
        }
        String alias = txtAlias.getText();
        int edad = leerEntero(txtEdad.getText(), "La edad debe ser un número entero.");
        int entrenamiento = leerEntero(txtEntrenamiento.getText(), "El nivel de entrenamiento debe ser un número entero.");

        if (Supernatural.TIPO.equals(tipo)) {
            return new Supernatural(alias, edad, entrenamiento, txtOrigenPoder.getText(),
                    chkControlEstable.isSelected(), chkPatrulla.isSelected());
        }
        return new Tecnologico(alias, edad, entrenamiento, chkVehiculo.isSelected());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esSup = Supernatural.TIPO.equals(cbTipo.getValue());
        boolean esTec = Tecnologico.TIPO.equals(cbTipo.getValue());
        txtOrigenPoder.setDisable(!esSup);
        chkControlEstable.setDisable(!esSup);
        chkPatrulla.setDisable(!esSup);
        chkVehiculo.setDisable(!esTec);
    }

    private void limpiarFormulario() {
        titanEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtAlias.clear();
        txtEdad.clear();
        txtEntrenamiento.clear();
        txtOrigenPoder.clear();
        chkControlEstable.setSelected(false);
        chkPatrulla.setSelected(false);
        chkVehiculo.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Titan titan) {
        return titan.getAlias() + " (" + titan.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
