package proyecto.resonanciaaudio.modelo;

/**
 * Entidad del catálogo tipo_articulo (tabla tipo_articulo en la BD).
 * Cada Articulo mantiene una referencia a su TipoArticulo: colaboración entre objetos del modelo.
 */
public class TipoArticulo {

    public static final TipoArticulo INSTRUMENTO = new TipoArticulo(1, "Instrumento");
    public static final TipoArticulo EQUIPO_SONIDO = new TipoArticulo(2, "Equipo de sonido");

    private final int id;
    private final String descripcion;

    public TipoArticulo(int id, String descripcion) {
        if (id <= 0) {
            throw new IllegalArgumentException("El id del tipo de artículo debe ser positivo.");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción del tipo de artículo es obligatoria.");
        }
        this.id = id;
        this.descripcion = descripcion.trim();
    }

    public int getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
