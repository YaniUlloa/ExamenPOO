package proyecto.resonanciaaudio.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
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

    private Articulo articuloActual;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cbEstadoDetalle.setItems(FXCollections.observableArrayList("Cotizado", "Pagado", "Entregado"));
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
            lblGarantia.setText(garantia.getMesesGarantia() + " meses");
        } else {
            lblGarantia.setText("Sin garantía");
        }

        if (articulo instanceof Instrumento inst) {
            String estuche = inst.isIncluyeEstuche() ? "Sí" : "No";
            lblDetalleEspecifico.setText(inst.getCuerdasOTeclas() + " cuerdas/teclas | Estuche: " + estuche);
        } else if (articulo instanceof EquipoSonido eq) {
            lblDetalleEspecifico.setText(eq.getPotenciaWatts() + " W | " + eq.getCantidadCanales() + " canales");
        } else {
            lblDetalleEspecifico.setText("Sin atributos adicionales");
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onGuardarEstado() {
        String nuevoEstado = cbEstadoDetalle.getValue();
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            lblErrorDetalle.setText("Selecciona un estado válido.");
            return;
        }
        articuloActual.setEstado(nuevoEstado);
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

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
    }
}