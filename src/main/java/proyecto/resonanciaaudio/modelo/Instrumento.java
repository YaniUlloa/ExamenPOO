package proyecto.resonanciaaudio.modelo;

public class Instrumento extends Articulo implements Garantizable {

    public static final String TIPO = "Instrumento";
    private static final double CARGO_AJUSTE = 15000;
    private static final double CARGO_ESTUCHE = 10000;

    private int cuerdasOTeclas;
    private boolean incluyeEstuche;

    public Instrumento(String codigo, String marca, int precioBase, String estado,
                       int cuerdasOTeclas, boolean incluyeEstuche) {
        super(codigo, marca, precioBase, estado);
        setCuerdasOTeclas(cuerdasOTeclas);
        this.incluyeEstuche = incluyeEstuche;
    }

    public int getCuerdasOTeclas() {
        return cuerdasOTeclas;
    }

    public void setCuerdasOTeclas(int cuerdasOTeclas) {
        if (cuerdasOTeclas < 4 || cuerdasOTeclas > 88) {
            throw new IllegalArgumentException("La cantidad de cuerdas o teclas debe estar entre 4 y 88.");
        }
        this.cuerdasOTeclas = cuerdasOTeclas;
    }

    public boolean isIncluyeEstuche() {
        return incluyeEstuche;
    }

    public void setIncluyeEstuche(boolean incluyeEstuche) {
        this.incluyeEstuche = incluyeEstuche;
    }

    @Override
    public int getMesesGarantia() {
        return 6;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double total = getPrecioBase() + CARGO_AJUSTE;
        if (incluyeEstuche) {
            total = total + CARGO_ESTUCHE;
        }
        return total;
    }
}