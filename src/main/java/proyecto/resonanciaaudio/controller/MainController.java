package proyecto.resonanciaaudio.controller;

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
import proyecto.resonanciaaudio.dao.ArticuloDAO;
import proyecto.resonanciaaudio.dao.PersistenciaException;
import proyecto.resonanciaaudio.modelo.Articulo;
import proyecto.resonanciaaudio.modelo.EquipoSonido;
import proyecto.resonanciaaudio.modelo.Instrumento;

import java.util.Locale;

public class MainController {

    private final ArticuloDAO dao = new proyecto.resonanciaaudio.dao.ArticuloJdbcDAO();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtPrecioBase;
    @FXML private TextField txtEstado;
    @FXML private TextField txtCuerdasOTeclas;
    @FXML private CheckBox chkIncluyeEstuche;
    @FXML private TextField txtPotenciaWatts;
    @FXML private TextField txtCantidadCanales;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Articulo> tabla;
    @FXML private TableColumn<Articulo, Integer> colId;
    @FXML private TableColumn<Articulo, String> colTipo;
    @FXML private TableColumn<Articulo, String> colCodigo;
    @FXML private TableColumn<Articulo, String> colMarca;
    @FXML private TableColumn<Articulo, Integer> colPrecioBase;
    @FXML private TableColumn<Articulo, String> colPrecioFinal;

    @FXML private Label lblMensaje;

    private Articulo enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Instrumento.TIPO, EquipoSonido.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colPrecioBase.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPrecioBase()));
        colPrecioFinal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioFinal())));
        tabla.setPlaceholder(new Label("No hay artículos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Articulo articulo;
        try {
            articulo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(articulo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(articulo) + " registrado correctamente.");
            } else {
                articulo.setId(enEdicion.getId());
                dao.actualizar(articulo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(articulo) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Articulo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un artículo de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtMarca.setText(seleccionado.getMarca());
        txtPrecioBase.setText(String.valueOf(seleccionado.getPrecioBase()));
        txtEstado.setText(seleccionado.getEstado());

        if (seleccionado instanceof Instrumento) {
            Instrumento inst = (Instrumento) seleccionado;
            txtCuerdasOTeclas.setText(String.valueOf(inst.getCuerdasOTeclas()));
            chkIncluyeEstuche.setSelected(inst.isIncluyeEstuche());
        } else if (seleccionado instanceof EquipoSonido) {
            EquipoSonido eq = (EquipoSonido) seleccionado;
            txtPotenciaWatts.setText(String.valueOf(eq.getPotenciaWatts()));
            txtCantidadCanales.setText(String.valueOf(eq.getCantidadCanales()));
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigo.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Articulo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un artículo de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Articulo crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String codigo = txtCodigo.getText();
        String marca = txtMarca.getText();
        int precioBase = leerEntero(txtPrecioBase.getText(), "Precio base: debe ser un número entero.");
        String estado = txtEstado.getText();

        if (Instrumento.TIPO.equals(tipo)) {
            int cuerdas = leerEntero(txtCuerdasOTeclas.getText(), "Cuerdas o teclas: debe ser un número entero.");
            return new Instrumento(codigo, marca, precioBase, estado, cuerdas, chkIncluyeEstuche.isSelected());
        }
        int potencia = leerEntero(txtPotenciaWatts.getText(), "Potencia: debe ser un número entero.");
        int canales = leerEntero(txtCantidadCanales.getText(), "Canales: debe ser un número entero.");
        return new EquipoSonido(codigo, marca, precioBase, estado, potencia, canales);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esInstrumento = Instrumento.TIPO.equals(cbTipo.getValue());
        boolean esEquipo = EquipoSonido.TIPO.equals(cbTipo.getValue());
        txtCuerdasOTeclas.setDisable(!esInstrumento);
        chkIncluyeEstuche.setDisable(!esInstrumento);
        txtPotenciaWatts.setDisable(!esEquipo);
        txtCantidadCanales.setDisable(!esEquipo);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtMarca.clear();
        txtPrecioBase.clear();
        txtEstado.clear();
        txtCuerdasOTeclas.clear();
        chkIncluyeEstuche.setSelected(false);
        txtPotenciaWatts.clear();
        txtCantidadCanales.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Articulo registro) {
        return registro.getCodigo() + " (" + registro.getTipo() + ")";
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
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