package proyecto.resonanciaaudio.dao;


import proyecto.resonanciaaudio.modelo.Articulo;
import java.util.List;
import java.util.Optional;

public interface ArticuloDAO {
    boolean insertar(Articulo articulo) throws PersistenciaException;
    Optional<Articulo> buscarPorCodigo(String codigo) throws PersistenciaException;
    List<Articulo> listarTodos() throws PersistenciaException;
    boolean actualizar(Articulo articulo) throws PersistenciaException;
    boolean eliminar(String codigo) throws PersistenciaException;
    int contarArticulosPorCliente(int idCliente) throws PersistenciaException;
    int contarActivosPorTipo(String tipo) throws PersistenciaException;
}
