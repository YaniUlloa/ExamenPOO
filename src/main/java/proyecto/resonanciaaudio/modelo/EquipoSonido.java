package proyecto.resonanciaaudio.modelo;

public class EquipoSonido extends Articulo implements Garantizable {

    public static final String TIPO = TipoArticulo.EQUIPO_SONIDO.getDescripcion();
    private static final int CARGO_INSTALACION = 20000;
    private static final int CARGO_POR_CANAL = 5000;

    private int potenciaWatts;
    private int canales;

    public EquipoSonido(String codigo, String marca, int precioBase, String estado,
                        int potenciaWatts, int canales) {
        super(TipoArticulo.EQUIPO_SONIDO, codigo, marca, precioBase, estado);
        setPotenciaWatts(potenciaWatts);
        setCanales(canales);
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        if (potenciaWatts < 10 || potenciaWatts > 5000) {
            throw new IllegalArgumentException("La potencia debe estar entre 10 y 5000 watts.");
        }
        this.potenciaWatts = potenciaWatts;
    }

    public int getCanales() {
        return canales;
    }

    public void setCanales(int canales) {
        if (canales < 1 || canales > 16) {
            throw new IllegalArgumentException("La cantidad de canales debe estar entre 1 y 16.");
        }
        this.canales = canales;
    }

    @Override
    public int mesesDeGarantia() {
        return 12;
    }

    @Override
    public int calcularPrecioFinal() {
        return getPrecioBase() + CARGO_INSTALACION + (canales * CARGO_POR_CANAL);
    }
}
