package proyecto.resonanciaaudio.modelo;

public abstract class Articulo {

    private int id;
    private String codigo;
    private String marca;
    private int precioBase;
    private String estado;

    protected Articulo(String codigo, String marca, int precioBase, String estado) {
        setCodigo(codigo);
        setMarca(marca);
        setPrecioBase(precioBase);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigo = codigo.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        if (precioBase < 1000 || precioBase > 2000000) {
            throw new IllegalArgumentException("El precio base debe estar entre $1.000 y $2.000.000.");
        }
        this.precioBase = precioBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado no puede estar vacío.");
        }
        this.estado = estado.trim();
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();
}