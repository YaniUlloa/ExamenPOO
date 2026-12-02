package proyecto.resonanciaaudio.modelo;


public enum EstadoArticulo {
    COTIZADO("Cotizado"),
    PAGADO("Pagado"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoArticulo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoArticulo siguienteEstado() {
        return switch (this) {
            case COTIZADO -> PAGADO;
            case PAGADO -> ENTREGADO;
            case ENTREGADO -> ENTREGADO;
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}