package proyecto.resonanciaaudio.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import proyecto.resonanciaaudio.dao.PersistenciaException;
import proyecto.resonanciaaudio.modelo.Articulo;
import proyecto.resonanciaaudio.modelo.EquipoSonido;
import proyecto.resonanciaaudio.modelo.Instrumento;
import proyecto.resonanciaaudio.repository.ArticuloRepository;

import java.io.IOException;
import java.util.Locale;

public class MainController {

    private ArticuloRepository repository;
    private final ObservableList<Articulo> listaBase = FXCollections.observableArrayList();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<String> cbEstado;
    @FXML private TextField txtCuerdasOTeclas;
    @FXML private CheckBox chkIncluyeEstuche;
    @FXML private TextField txtPotenciaWatts;
    @FXML private TextField txtCantidadCanales;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Button btnVerDetalle;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TextField txtBuscar;
    @FXML private TableView<Articulo> tabla;
    @FXML private TableColumn<Articulo, Integer> colId;
    @FXML private TableColumn<Articulo, String> colTipo;
    @FXML private TableColumn<Articulo, String> colCodigo;
    @FXML private TableColumn<Articulo, String> colMarca;
    @FXML private TableColumn<Articulo, String> colPrecioBase;
    @FXML private TableColumn<Articulo, String> colPrecioFinal;

    @FXML private Label lblMensaje;

    private Articulo enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Instrumento.TIPO, EquipoSonido.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbEstado.setItems(FXCollections.observableArrayList(Articulo.ESTADOS));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colPrecioBase.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().getPrecioBase())));
        colPrecioFinal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioFinal())));
        tabla.setPlaceholder(new Label("No hay artículos para mostrar."));

        // Los botones que actúan sobre una fila se habilitan solo si hay una seleccionada
        btnVerDetalle.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnEditar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());

        configurarFiltro();
        limpiarFormulario();
    }

    /** Recibe el Repository desde App (inyección) y carga los datos iniciales. */
    public void setRepository(ArticuloRepository repository) {
        this.repository = repository;
        cargarTabla();
    }

    private void configurarFiltro() {
        FilteredList<Articulo> listaFiltrada = new FilteredList<>(listaBase, item -> true);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            String filtro = (nuevo == null) ? "" : nuevo.trim().toLowerCase(LOCALE_CL);
            listaFiltrada.setPredicate(articulo -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                String codigo = articulo.getCodigo() != null ? articulo.getCodigo().toLowerCase(LOCALE_CL) : "";
                String marca = articulo.getMarca() != null ? articulo.getMarca().toLowerCase(LOCALE_CL) : "";
                String tipo = articulo.getTipo() != null ? articulo.getTipo().toLowerCase(LOCALE_CL) : "";
                return codigo.contains(filtro) || marca.contains(filtro) || tipo.contains(filtro);
            });
        });

        SortedList<Articulo> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(listaOrdenada);
    }

    @FXML
    private void onVerDetalle() {
        Articulo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un artículo de la tabla para ver su detalle.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/proyecto/resonanciaaudio/Detalle-view.fxml"));
            Parent root = loader.load();

            DetalleController detalleController = loader.getController();
            detalleController.setArticulo(seleccionado);

            Stage modalStage = new Stage();
            modalStage.setTitle("Detalle de artículo - " + seleccionado.getCodigo());
            modalStage.initModality(Modality.WINDOW_MODAL);
            modalStage.initOwner(tabla.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.showAndWait();

            if (detalleController.isGuardado()) {
                seleccionado.setEstado(detalleController.getEstadoSeleccionado());
                repository.modificar(seleccionado);   // valida el flujo de estados y guarda
                cargarTabla();
                mostrarExito("Estado actualizado a " + seleccionado.getEstado()
                        + " para " + describir(seleccionado) + ".");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la vista de detalle: " + e.getMessage());
        } catch (IllegalArgumentException | PersistenciaException e) {
            cargarTabla();   // descarta el cambio en memoria y vuelve a mostrar lo que hay en la BD
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onRegistrar() {
        Articulo articulo;
        try {
            articulo = crearDesdeFormulario();
            if (enEdicion == null) {
                repository.registrar(articulo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(articulo) + " registrado correctamente.");
            } else {
                articulo.setId(enEdicion.getId());
                repository.modificar(articulo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(articulo) + " actualizado correctamente.");
            }
        } catch (IllegalArgumentException | PersistenciaException e) {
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
        limpiarFormulario();
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtMarca.setText(seleccionado.getMarca());
        txtPrecioBase.setText(String.valueOf(seleccionado.getPrecioBase()));
        cbEstado.setValue(seleccionado.getEstado());

        if (seleccionado instanceof Instrumento) {
            Instrumento inst = (Instrumento) seleccionado;
            txtCuerdasOTeclas.setText(String.valueOf(inst.getCuerdasOTeclas()));
            chkIncluyeEstuche.setSelected(inst.isIncluyeEstuche());
        } else if (seleccionado instanceof EquipoSonido) {
            EquipoSonido eq = (EquipoSonido) seleccionado;
            txtPotenciaWatts.setText(String.valueOf(eq.getPotenciaWatts()));
            txtCantidadCanales.setText(String.valueOf(eq.getCanales()));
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
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + describir(seleccionado) + "? Esta acción no se puede deshacer.",
                ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setHeaderText("Confirmar eliminación");
        confirmacion.initOwner(tabla.getScene().getWindow());
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }
        try {
            repository.eliminar(seleccionado);
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            listaBase.remove(seleccionado);   // se quita de la colección observable; la tabla se actualiza sola
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            cargarTabla();
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            listaBase.setAll(repository.obtenerTodos());
        } catch (PersistenciaException e) {
            listaBase.clear();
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
        String estado = cbEstado.getValue();
        if (estado == null) {
            throw new IllegalArgumentException("Selecciona el estado.");
        }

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
            return Integer.parseInt(texto == null ? "" : texto.trim());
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
        cbEstado.setValue(Articulo.ESTADO_COTIZADO);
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

    private String formatearPrecio(int precio) {
        return String.format(LOCALE_CL, "$%,d", precio);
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