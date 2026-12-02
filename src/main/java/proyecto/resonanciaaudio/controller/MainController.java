package proyecto.resonanciaaudio.controller;


import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import proyecto.resonanciaaudio.dao.ArticuloJdbcDAO;
import proyecto.resonanciaaudio.dao.ClienteDAO;
import proyecto.resonanciaaudio.dao.ClienteJdbcDAO;
import proyecto.resonanciaaudio.dao.PersistenciaException;
import proyecto.resonanciaaudio.modelo.*;
import proyecto.resonanciaaudio.repository.ArticuloRepository;
import proyecto.resonanciaaudio.repository.ClienteRepository;

import java.util.Locale;


public class MainController {

    private final ClienteDAO dao = new proyecto.resonanciaaudio.dao.ClienteJdbcDAO();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtPrecioBase;
    @FXML private Label lblDato1;
    @FXML private TextField txtDato1;
    @FXML private Label lblDato2;
    @FXML private ComboBox<String> cmbEstuche;
    @FXML private TextField txtCanales;
    @FXML private Label lblResumenCalculo;

    @FXML private TextField txtFiltro;
    @FXML private TableView<Articulo> tblArticulos;
    @FXML private TableColumn<Articulo, String> colCodigo;
    @FXML private TableColumn<Articulo, String> colTipo;
    @FXML private TableColumn<Articulo, String> colMarca;
    @FXML private TableColumn<Articulo, String> colModelo;
    @FXML private TableColumn<Articulo, String> colDetalle;
    @FXML private TableColumn<Articulo, String> colGarantia;
    @FXML private TableColumn<Articulo, String> colPrecioFinal;
    @FXML private TableColumn<Articulo, String> colEstado;
    @FXML private TableColumn<Articulo, String> colCliente;

    private final ClienteRepository clienteRepository;
    private final ArticuloRepository articuloRepository;
    private final ObservableList<Articulo> listaArticulos;
    private FilteredList<Articulo> listaFiltrada;

    public MainController() {
        this.clienteRepository = new ClienteRepository(new ClienteJdbcDAO());
        this.articuloRepository = new ArticuloRepository(new ArticuloJdbcDAO());
        this.listaArticulos = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Instrumento", "Equipo de sonido"));
        cmbTipo.getSelectionModel().selectFirst();

        cmbEstuche.setItems(FXCollections.observableArrayList("Sí", "No"));

        configurarCambioTipo();
        configurarTabla();
        configurarFiltroDinamico();
        configurarSeleccionTabla();
        configurarVistaPreviaCalculo();
        cargarDatos();
    }

    private void configurarCambioTipo() {
        cmbTipo.valueProperty().addListener((obs, viejo, nuevo) -> {
            boolean esInstrumento = "Instrumento".equals(nuevo);
            lblDato1.setText(esInstrumento ? "Cuerdas / Teclas:" : "Potencia (Watts):");
            txtDato1.setPromptText(esInstrumento ? "4 a 88" : "10 a 5000");

            lblDato2.setText(esInstrumento ? "Incluye estuche:" : "Canales (1 a 16):");
            cmbEstuche.setVisible(esInstrumento);
            cmbEstuche.setManaged(esInstrumento);
            txtCanales.setVisible(!esInstrumento);
            txtCanales.setManaged(!esInstrumento);
            actualizarVistaPrevia();
        });
    }

    private void configurarVistaPreviaCalculo() {
        txtPrecioBase.textProperty().addListener((o, a, b) -> actualizarVistaPrevia());
        txtDato1.textProperty().addListener((o, a, b) -> actualizarVistaPrevia());
        txtCanales.textProperty().addListener((o, a, b) -> actualizarVistaPrevia());
        cmbEstuche.valueProperty().addListener((o, a, b) -> actualizarVistaPrevia());
    }

    private void actualizarVistaPrevia() {
        try {
            int base = Integer.parseInt(txtPrecioBase.getText().trim());
            if ("Instrumento".equals(cmbTipo.getValue())) {
                boolean estuche = "Sí".equals(cmbEstuche.getValue());
                int total = base + 15000 + (estuche ? 10000 : 0);
                lblResumenCalculo.setText("Precio final estimado: $" + total + " | Garantía: 6 meses");
            } else {
                int canales = txtCanales.getText().isBlank() ? 0 : Integer.parseInt(txtCanales.getText().trim());
                int total = base + 20000 + (canales * 5000);
                lblResumenCalculo.setText("Precio final estimado: $" + total + " | Garantía: 12 meses");
            }
        } catch (NumberFormatException e) {
            int meses = "Instrumento".equals(cmbTipo.getValue()) ? 6 : 12;
            lblResumenCalculo.setText("Precio final estimado: $0 | Garantía: " + meses + " meses");
        }
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoDescripcion()));
        colMarca.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMarca()));
        colModelo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getModelo()));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetalleEspecifico()));
        colGarantia.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().mesesDeGarantia() + " meses"));
        colPrecioFinal.setCellValueFactory(d -> new SimpleStringProperty("$" + d.getValue().calcularPrecioFinal()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().toString()));
    }

    private void configurarFiltroDinamico() {
        listaFiltrada = new FilteredList<>(listaArticulos, p -> true);
        txtFiltro.textProperty().addListener((obs, anterior, nuevo) -> {
            String criterio = (nuevo == null) ? "" : nuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(art -> {
                if (criterio.isEmpty()) {
                    return true;
                }
                return art.getCodigo().toLowerCase().contains(criterio)
                        || art.getMarca().toLowerCase().contains(criterio)
                        || art.getModelo().toLowerCase().contains(criterio)
                        || art.getTipoDescripcion().toLowerCase().contains(criterio)
                        || art.getEstado().getEtiqueta().toLowerCase().contains(criterio)
                        || art.getCliente().getNombreCompleto().toLowerCase().contains(criterio)
                        || art.getCliente().getRut().toLowerCase().contains(criterio);
            });
        });
        tblArticulos.setItems(listaFiltrada);
    }

    private void configurarSeleccionTabla() {
        tblArticulos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                txtCodigo.setText(sel.getCodigo());
                txtCodigo.setDisable(true); // Código no modificable una vez registrado
                txtMarca.setText(sel.getMarca());
                txtModelo.setText(sel.getModelo());
                txtPrecioBase.setText(String.valueOf(sel.getPrecioBase()));

                Cliente c = sel.getCliente();
                txtRut.setText(c.getRut());
                txtNombreCliente.setText(c.getNombreCompleto());
                txtTelefono.setText(c.getTelefono());

                if (sel instanceof Instrumento inst) {
                    cmbTipo.setValue("Instrumento");
                    txtDato1.setText(String.valueOf(inst.getCantidadCuerdasOTeclas()));
                    cmbEstuche.setValue(inst.isIncluyeEstuche() ? "Sí" : "No");
                } else if (sel instanceof EquipoSonido eq) {
                    cmbTipo.setValue("Equipo de sonido");
                    txtDato1.setText(String.valueOf(eq.getPotenciaWatts()));
                    txtCanales.setText(String.valueOf(eq.getCantidadCanales()));
                }
                cmbTipo.setDisable(true);
            }
        });
    }

    private void cargarDatos() {
        try {
            listaArticulos.setAll(articuloRepository.listarTodos());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de carga", e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            Cliente cliente = clienteRepository.registrarOObtenerCliente(
                    txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText()
            );
            Articulo articulo = construirArticuloDesdeFormulario(cliente, EstadoArticulo.COTIZADO);
            articuloRepository.registrarArticulo(articulo);
            cargarDatos();
            handleLimpiar();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro exitoso", "Artículo registrado en estado Cotizado.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de datos", e.getMessage());
        }
    }

    @FXML
    private void handleActualizar() {
        Articulo seleccionado = tblArticulos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un artículo de la tabla para modificar.");
            return;
        }
        try {
            Cliente cliente = clienteRepository.registrarOObtenerCliente(
                    txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText()
            );
            Articulo actualizado = construirArticuloDesdeFormulario(cliente, seleccionado.getEstado());
            articuloRepository.actualizarArticulo(actualizado);
            cargarDatos();
            handleLimpiar();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización exitosa", "El artículo fue actualizado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de datos", e.getMessage());
        }
    }

    @FXML
    private void handleAvanzarEstado() {
        Articulo seleccionado = tblArticulos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un artículo para avanzar su estado.");
            return;
        }
        try {
            articuloRepository.avanzarEstadoArticulo(seleccionado);
            cargarDatos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado actualizado",
                    "Nuevo estado de " + seleccionado.getCodigo() + ": " + seleccionado.getEstado().getEtiqueta());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cambio de estado", e.getMessage());
        }
    }

    @FXML
    private void handleEliminar() {
        Articulo seleccionado = tblArticulos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un artículo de la tabla para eliminar.");
            return;
        }
        try {
            articuloRepository.eliminarArticulo(seleccionado.getCodigo());
            cargarDatos();
            handleLimpiar();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminación exitosa", "Artículo eliminado del sistema.");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        cmbTipo.setDisable(false);
        cmbTipo.getSelectionModel().selectFirst();
        txtMarca.clear();
        txtModelo.clear();
        txtPrecioBase.clear();
        txtDato1.clear();
        cmbEstuche.getSelectionModel().clearSelection();
        txtCanales.clear();
        txtRut.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        tblArticulos.getSelectionModel().clearSelection();
    }

    private Articulo construirArticuloDesdeFormulario(Cliente cliente, EstadoArticulo estado) {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        if (!codigo.matches("^AUD-[0-9]{3}$")) {
            throw new IllegalArgumentException("El código debe tener el formato AUD-001.");
        }
        String marca = txtMarca.getText() == null ? "" : txtMarca.getText().trim();
        if (marca.isEmpty()) {
            throw new IllegalArgumentException("La marca es obligatoria.");
        }
        String modelo = txtModelo.getText() == null ? "" : txtModelo.getText().trim();
        if (modelo.isEmpty()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }

        int precioBase;
        try {
            precioBase = Integer.parseInt(txtPrecioBase.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El precio base debe ser un número entero entre $1.000 y $2.000.000.");
        }
        if (precioBase < 1000 || precioBase > 2000000) {
            throw new IllegalArgumentException("El precio base debe estar entre $1.000 y $2.000.000.");
        }

        if ("Instrumento".equals(cmbTipo.getValue())) {
            int cuerdasOTeclas;
            try {
                cuerdasOTeclas = Integer.parseInt(txtDato1.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La cantidad de cuerdas o teclas debe ser un número entre 4 y 88.");
            }
            if (cuerdasOTeclas < 4 || cuerdasOTeclas > 88) {
                throw new IllegalArgumentException("La cantidad de cuerdas o teclas debe estar entre 4 y 88.");
            }
            String estucheSel = cmbEstuche.getValue();
            if (!"Sí".equals(estucheSel) && !"No".equals(estucheSel)) {
                throw new IllegalArgumentException("Seleccione Sí o No.");
            }
            return new Instrumento(codigo, marca, modelo, precioBase, estado, cliente, cuerdasOTeclas, "Sí".equals(estucheSel));
        } else {
            int potencia;
            try {
                potencia = Integer.parseInt(txtDato1.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La potencia debe ser un número entre 10 y 5.000 W.");
            }
            if (potencia < 10 || potencia > 5000) {
                throw new IllegalArgumentException("La potencia debe estar entre 10 y 5.000 W.");
            }
            int canales;
            try {
                canales = Integer.parseInt(txtCanales.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La cantidad de canales debe ser un número entre 1 y 16.");
            }
            if (canales < 1 || canales > 16) {
                throw new IllegalArgumentException("La cantidad de canales debe estar entre 1 y 16.");
            }
            return new EquipoSonido(codigo, marca, modelo, precioBase, estado, cliente, potencia, canales);
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}