package proyecto.resonanciaaudio.modelo;


public class Instrumento extends Articulo {
    private int cantidadCuerdasOTeclas;
    private boolean incluyeEstuche;

    public Instrumento(String codigo, String marca, String modelo, int precioBase,
                       EstadoArticulo estado, Cliente cliente,
                       int cantidadCuerdasOTeclas, boolean incluyeEstuche) {
        super(codigo, marca, modelo, precioBase, estado, cliente);
        this.cantidadCuerdasOTeclas = cantidadCuerdasOTeclas;
        this.incluyeEstuche = incluyeEstuche;
    }

    public Instrumento(String codigo, String marca, String modelo, int precioBase,
                       Cliente cliente, int cantidadCuerdasOTeclas, boolean incluyeEstuche) {
        this(codigo, marca, modelo, precioBase, EstadoArticulo.COTIZADO, cliente, cantidadCuerdasOTeclas, incluyeEstuche);
    }

    @Override
    public int calcularPrecioFinal() {
        int costoPuestaAPunto = 15000;
        int costoEstuche = incluyeEstuche ? 10000 : 0;
        return getPrecioBase() + costoPuestaAPunto + costoEstuche;
    }

    @Override
    public int mesesDeGarantia() {
        return 6;
    }

    @Override
    public String getTipoDescripcion() {
        return "Instrumento";
    }

    @Override
    public String getDetalleEspecifico() {
        return cantidadCuerdasOTeclas + " cuerdas/teclas | Estuche: " + (incluyeEstuche ? "Sí" : "No");
    }

    public int getCantidadCuerdasOTeclas() {
        return cantidadCuerdasOTeclas;
    }

    public void setCantidadCuerdasOTeclas(int cantidadCuerdasOTeclas) {
        this.cantidadCuerdasOTeclas = cantidadCuerdasOTeclas;
    }

    public boolean isIncluyeEstuche() {
        return incluyeEstuche;
    }

    public void setIncluyeEstuche(boolean incluyeEstuche) {
        this.incluyeEstuche = incluyeEstuche;
    }
}