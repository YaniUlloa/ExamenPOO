package proyecto.resonanciaaudio.modelo;


public abstract class Articulo implements Garantizable {
    private final String codigo;
    private String marca;
    private String modelo;
    private int precioBase;
    private EstadoArticulo estado;
    private Cliente cliente;

    protected Articulo(String codigo, String marca, String modelo, int precioBase, EstadoArticulo estado, Cliente cliente) {
        this.codigo = codigo;
        this.marca = marca;
        this.modelo = modelo;
        this.precioBase = precioBase;
        this.estado = (estado != null) ? estado : EstadoArticulo.COTIZADO;
        this.cliente = cliente;
    }

    protected Articulo(String codigo, String marca, String modelo, int precioBase, Cliente cliente) {
        this(codigo, marca, modelo, precioBase, EstadoArticulo.COTIZADO, cliente);
    }

    public abstract int calcularPrecioFinal();

    public abstract String getTipoDescripcion();

    public abstract String getDetalleEspecifico();

    // Sobrecarga de métodos para gestión del flujo de estado
    public void avanzarEstado() {
        this.estado = this.estado.siguienteEstado();
    }

    public void avanzarEstado(EstadoArticulo nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El nuevo estado no puede ser nulo.");
        }
        if (nuevoEstado.ordinal() < this.estado.ordinal()) {
            throw new IllegalArgumentException("No se puede retroceder el estado del artículo.");
        }
        this.estado = nuevoEstado;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        this.precioBase = precioBase;
    }

    public EstadoArticulo getEstado() {
        return estado;
    }

    public void setEstado(EstadoArticulo estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}