package proyecto.resonanciaaudio.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import proyecto.resonanciaaudio.modelo.Articulo;
import proyecto.resonanciaaudio.modelo.EquipoSonido;
import proyecto.resonanciaaudio.modelo.Garantizable;
import proyecto.resonanciaaudio.modelo.Instrumento;

import java.util.Locale;

public class DetalleController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private Label lblCodigo;
    @FXML private Label lblTipo;
    @FXML private Label lblMarca;
    @FXML private Label lblPrecioBase;
    @FXML private Label lblPrecioFinal;
    @FXML private Label lblGarantia;
    @FXML private Label lblDetalleEspecifico;
    @FXML private ComboBox<String> cbEstadoDetalle;
    @FXML private Label lblErrorDetalle;
    @FXML private Button btnGuardarEstado;
    @FXML private Button btnCerrar;

    private Articulo articuloActual;
    private String estadoSeleccionado;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cbEstadoDetalle.setItems(FXCollections.observableArrayList(Articulo.ESTADOS));
    }

    public void setArticulo(Articulo articulo) {
        this.articuloActual = articulo;
        if (articulo == null) {
            return;
        }

        lblCodigo.setText(articulo.getCodigo());
        lblTipo.setText(articulo.getTipo());
        lblMarca.setText(articulo.getMarca());
        lblPrecioBase.setText(formatearPrecio(articulo.getPrecioBase()));
        lblPrecioFinal.setText(formatearPrecio(articulo.calcularPrecioFinal()));
        cbEstadoDetalle.setValue(articulo.getEstado());

        if (articulo instanceof Garantizable garantia) {
            lblGarantia.setText(garantia.mesesDeGarantia() + " meses");
        } else {
            lblGarantia.setText("Sin garantía");
        }

        if (articulo instanceof Instrumento inst) {
            String estuche = inst.isIncluyeEstuche() ? "Sí" : "No";
            lblDetalleEspecifico.setText(inst.getCuerdasOTeclas() + " cuerdas/teclas | Estuche: " + estuche);
        } else if (articulo instanceof EquipoSonido eq) {
            lblDetalleEspecifico.setText(eq.getPotenciaWatts() + " W | " + eq.getCanales() + " canales");
        } else {
            lblDetalleEspecifico.setText("Sin atributos adicionales");
        }
    }

    /** true si el usuario presionó "Guardar estado" y eligió un estado distinto al actual. */
    public boolean isGuardado() {
        return guardado;
    }

    /** Estado elegido en la ventana. El controlador principal lo aplica y lo envía al repositorio. */
    public String getEstadoSeleccionado() {
        return estadoSeleccionado;
    }

    @FXML
    private void onGuardarEstado() {
        String nuevoEstado = cbEstadoDetalle.getValue();
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            lblErrorDetalle.setText("Selecciona un estado válido.");
            return;
        }
        if (articuloActual != null && nuevoEstado.equals(articuloActual.getEstado())) {
            lblErrorDetalle.setText("El artículo ya está en estado " + nuevoEstado + ".");
            return;
        }
        // No se modifica el objeto aquí: si la regla de negocio lo rechaza,
        // el artículo de la tabla no debe quedar con un estado que no se guardó.
        estadoSeleccionado = nuevoEstado;
        guardado = true;
        cerrarVentana();
    }

    @FXML
    private void onCerrar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) lblCodigo.getScene().getWindow();
        stage.close();
    }

    private String formatearPrecio(int precio) {
        return String.format(LOCALE_CL, "$%,d", precio);
    }
}
