package proyecto.resonanciaaudio.modelo;


public class EquipoSonido extends Articulo {
    private int potenciaWatts;
    private int cantidadCanales;

    public EquipoSonido(String codigo, String marca, String modelo, int precioBase,
                        EstadoArticulo estado, Cliente cliente,
                        int potenciaWatts, int cantidadCanales) {
        super(codigo, marca, modelo, precioBase, estado, cliente);
        this.potenciaWatts = potenciaWatts;
        this.cantidadCanales = cantidadCanales;
    }

    public EquipoSonido(String codigo, String marca, String modelo, int precioBase,
                        Cliente cliente, int potenciaWatts, int cantidadCanales) {
        this(codigo, marca, modelo, precioBase, EstadoArticulo.COTIZADO, cliente, potenciaWatts, cantidadCanales);
    }

    @Override
    public int calcularPrecioFinal() {
        int costoInstalacion = 20000;
        int costoCanales = cantidadCanales * 5000;
        return getPrecioBase() + costoInstalacion + costoCanales;
    }

    @Override
    public int mesesDeGarantia() {
        return 12;
    }

    @Override
    public String getTipoDescripcion() {
        return "Equipo de sonido";
    }

    @Override
    public String getDetalleEspecifico() {
        return potenciaWatts + " W | " + cantidadCanales + " canales";
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        this.potenciaWatts = potenciaWatts;
    }

    public int getCantidadCanales() {
        return cantidadCanales;
    }

    public void setCantidadCanales(int cantidadCanales) {
        this.cantidadCanales = cantidadCanales;
    }
}
