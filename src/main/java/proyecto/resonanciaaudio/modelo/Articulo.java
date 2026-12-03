package proyecto.resonanciaaudio.modelo;

import java.util.List;

public abstract class Articulo {

    public static final String ESTADO_COTIZADO = "Cotizado";
    public static final String ESTADO_PAGADO = "Pagado";
    public static final String ESTADO_ENTREGADO = "Entregado";

    /** Estados válidos en el orden del flujo de negocio: Cotizado -> Pagado -> Entregado. */
    public static final List<String> ESTADOS = List.of(ESTADO_COTIZADO, ESTADO_PAGADO, ESTADO_ENTREGADO);

    private static final int LARGO_MAXIMO_CODIGO = 80;
    private static final int LARGO_MAXIMO_MARCA = 80;
    private static final int PRECIO_MINIMO = 1000;
    private static final int PRECIO_MAXIMO = 2000000;

    private int id;
    private final TipoArticulo tipoArticulo;   // colaboración: referencia a otra clase del modelo
    private String codigo;
    private String marca;
    private int precioBase;
    private String estado;

    protected Articulo(TipoArticulo tipoArticulo, String codigo, String marca, int precioBase, String estado) {
        if (tipoArticulo == null) {
            throw new IllegalArgumentException("El tipo de artículo es obligatorio.");
        }
        this.tipoArticulo = tipoArticulo;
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
        if (codigo.trim().length() > LARGO_MAXIMO_CODIGO) {
            throw new IllegalArgumentException("El código no puede superar los " + LARGO_MAXIMO_CODIGO + " caracteres.");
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
        if (marca.trim().length() > LARGO_MAXIMO_MARCA) {
            throw new IllegalArgumentException("La marca no puede superar los " + LARGO_MAXIMO_MARCA + " caracteres.");
        }
        this.marca = marca.trim();
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        if (precioBase < PRECIO_MINIMO || precioBase > PRECIO_MAXIMO) {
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
        String limpio = estado.trim();
        for (String valido : ESTADOS) {
            if (valido.equalsIgnoreCase(limpio)) {
                this.estado = valido;
                return;
            }
        }
        throw new IllegalArgumentException("El estado debe ser Cotizado, Pagado o Entregado.");
    }

    public TipoArticulo getTipoArticulo() {
        return tipoArticulo;
    }

    /** Descripción del tipo, tomada del objeto TipoArticulo asociado. */
    public String getTipo() {
        return tipoArticulo.getDescripcion();
    }

    /** Precio final de venta, en pesos. */
    public abstract int calcularPrecioFinal();
}
