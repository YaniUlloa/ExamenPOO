package proyecto.resonanciaaudio.modelo;

public class EquipoSonido extends Articulo implements Garantizable {

    public static final String TIPO = "Equipo de sonido";
    private static final double CARGO_REVISION = 20000;
    private static final double CARGO_POR_CANAL = 5000;

    private int potenciaWatts;
    private int cantidadCanales;

    public EquipoSonido(String codigo, String marca, int precioBase, String estado,
                        int potenciaWatts, int cantidadCanales) {
        super(codigo, marca, precioBase, estado);
        setPotenciaWatts(potenciaWatts);
        setCantidadCanales(cantidadCanales);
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

    public int getCantidadCanales() {
        return cantidadCanales;
    }

    public void setCantidadCanales(int cantidadCanales) {
        if (cantidadCanales < 1 || cantidadCanales > 16) {
            throw new IllegalArgumentException("La cantidad de canales debe estar entre 1 y 16.");
        }
        this.cantidadCanales = cantidadCanales;
    }

    @Override
    public int getMesesGarantia() {
        return 12;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase() + CARGO_REVISION + (cantidadCanales * CARGO_POR_CANAL);
    }
}