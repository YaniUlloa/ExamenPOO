package proyecto.resonanciaaudio.modelo;

public class Instrumento extends Articulo implements Garantizable {

    public static final String TIPO = TipoArticulo.INSTRUMENTO.getDescripcion();
    private static final int CARGO_PUESTA_A_PUNTO = 15000;
    private static final int CARGO_ESTUCHE = 10000;

    private int cuerdasOTeclas;
    private boolean incluyeEstuche;

    public Instrumento(String codigo, String marca, int precioBase, String estado,
                       int cuerdasOTeclas, boolean incluyeEstuche) {
        super(TipoArticulo.INSTRUMENTO, codigo, marca, precioBase, estado);
        setCuerdasOTeclas(cuerdasOTeclas);
        setIncluyeEstuche(incluyeEstuche);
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
    public int mesesDeGarantia() {
        return 6;
    }

    @Override
    public int calcularPrecioFinal() {
        int total = getPrecioBase() + CARGO_PUESTA_A_PUNTO;
        if (incluyeEstuche) {
            total += CARGO_ESTUCHE;
        }
        return total;
    }
}