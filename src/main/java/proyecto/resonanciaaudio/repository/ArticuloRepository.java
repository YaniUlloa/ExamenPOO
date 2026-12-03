package proyecto.resonanciaaudio.repository;

import proyecto.resonanciaaudio.dao.ArticuloDAO;
import proyecto.resonanciaaudio.dao.PersistenciaException;
import proyecto.resonanciaaudio.modelo.Articulo;

import java.util.List;
import java.util.Optional;

/**
 * Capa intermedia entre el controlador y el DAO.
 * Aplica las reglas de negocio (código único y flujo de estados
 * Cotizado -> Pagado -> Entregado) antes de delegar la persistencia al DAO.
 */
public class ArticuloRepository {

    private final ArticuloDAO articuloDAO;

    // Constructor con inyección de la interfaz DAO (permite cambiar la implementación o usar una de prueba)
    public ArticuloRepository(ArticuloDAO articuloDAO) {
        if (articuloDAO == null) {
            throw new IllegalArgumentException("El DAO de artículos no puede ser nulo.");
        }
        this.articuloDAO = articuloDAO;
    }

    public List<Articulo> obtenerTodos() throws PersistenciaException {
        return articuloDAO.obtenerTodos();
    }

    public Optional<Articulo> buscarPorCodigo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código a buscar es obligatorio.");
        }
        String buscado = codigo.trim();
        return articuloDAO.obtenerTodos().stream()
                .filter(a -> a.getCodigo().equalsIgnoreCase(buscado))
                .findFirst();
    }

    private Optional<Articulo> buscarPorId(int id) throws PersistenciaException {
        return articuloDAO.obtenerTodos().stream()
                .filter(a -> a.getId() == id)
                .findFirst();
    }

    public void registrar(Articulo articulo) throws PersistenciaException {
        if (articulo == null) {
            throw new IllegalArgumentException("El artículo no puede ser nulo.");
        }
        articulo.setCodigo(articulo.getCodigo().toUpperCase());

        if (buscarPorCodigo(articulo.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un artículo con el código " + articulo.getCodigo() + ".");
        }
        articuloDAO.insertar(articulo);
    }

    public void modificar(Articulo articulo) throws PersistenciaException {
        if (articulo == null || articulo.getId() <= 0) {
            throw new IllegalArgumentException("Seleccione un artículo válido para actualizar.");
        }
        articulo.setCodigo(articulo.getCodigo().toUpperCase());

        Articulo actual = buscarPorId(articulo.getId())
                .orElseThrow(() -> new PersistenciaException("El artículo ya no existe en la base de datos."));

        // El código debe seguir siendo único (puede repetirse solo consigo mismo)
        Optional<Articulo> mismoCodigo = buscarPorCodigo(articulo.getCodigo());
        if (mismoCodigo.isPresent() && mismoCodigo.get().getId() != articulo.getId()) {
            throw new IllegalArgumentException("Ya existe otro artículo con el código " + articulo.getCodigo() + ".");
        }

        validarCambioDeEstado(actual.getEstado(), articulo.getEstado());
        articuloDAO.actualizar(articulo);
    }

    public void eliminar(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new IllegalArgumentException("Seleccione un artículo válido para eliminar.");
        }
        articuloDAO.eliminar(id);
    }

    // Sobrecarga: misma operación, recibiendo el objeto completo en vez del id
    public void eliminar(Articulo articulo) throws PersistenciaException {
        if (articulo == null) {
            throw new IllegalArgumentException("Seleccione un artículo válido para eliminar.");
        }
        eliminar(articulo.getId());
    }

    /**
     * Regla de negocio: el estado solo puede mantenerse o avanzar un paso
     * (Cotizado -> Pagado -> Entregado). No se puede retroceder ni saltar etapas.
     */
    private void validarCambioDeEstado(String estadoActual, String estadoNuevo) {
        int posActual = Articulo.ESTADOS.indexOf(estadoActual);
        int posNueva = Articulo.ESTADOS.indexOf(estadoNuevo);

        if (posNueva == posActual) {
            return;
        }
        if (posNueva < posActual) {
            throw new IllegalArgumentException("No se puede retroceder el estado de "
                    + estadoActual + " a " + estadoNuevo + ".");
        }
        if (posNueva > posActual + 1) {
            throw new IllegalArgumentException("No se puede pasar de " + estadoActual + " a " + estadoNuevo
                    + ". El flujo es Cotizado -> Pagado -> Entregado.");
        }
    }
}
