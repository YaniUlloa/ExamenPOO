package proyecto.resonanciaaudio.repository;

import proyecto.resonanciaaudio.dao.ArticuloDAO;
import proyecto.resonanciaaudio.dao.ArticuloJdbcDAO;
import proyecto.resonanciaaudio.dao.PersistenciaException;
import proyecto.resonanciaaudio.modelo.Articulo;

import java.util.List;
import java.util.Optional;

public class ArticuloRepository {

    private final ArticuloDAO articuloDAO;

    // Constructor por defecto que inyecta la implementación JDBC
    public ArticuloRepository() {
        this(new ArticuloJdbcDAO());
    }

    // Constructor con inyección de interfaz DAO (cumple IE 2.7.1 e IE 3.4.1)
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
        return articuloDAO.buscarPorCodigo(codigo.trim().toUpperCase());
    }

    public void registrar(Articulo articulo) throws PersistenciaException {
        if (articulo == null) {
            throw new IllegalArgumentException("El artículo no puede ser nulo.");
        }

        String codigoNormalizado = articulo.getCodigo() != null
                ? articulo.getCodigo().trim().toUpperCase()
                : "";
        articulo.setCodigo(codigoNormalizado);

        if (articuloDAO.buscarPorCodigo(codigoNormalizado).isPresent()) {
            throw new IllegalArgumentException("Ya existe un artículo con el código " + codigoNormalizado + ".");
        }
        articuloDAO.insertar(articulo);
    }

    public void modificar(Articulo articulo) throws PersistenciaException {
        if (articulo == null || articulo.getId() <= 0) {
            throw new IllegalArgumentException("Seleccione un artículo válido para actualizar.");
        }
        if (articulo.getCodigo() != null) {
            articulo.setCodigo(articulo.getCodigo().trim().toUpperCase());
        }
        articuloDAO.actualizar(articulo);
    }

    public void eliminar(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new IllegalArgumentException("Seleccione un artículo válido para eliminar.");
        }
        articuloDAO.eliminar(id);
    }
}