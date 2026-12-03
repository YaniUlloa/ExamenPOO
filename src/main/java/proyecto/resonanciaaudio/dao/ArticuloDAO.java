package proyecto.resonanciaaudio.dao;

import proyecto.resonanciaaudio.modelo.Articulo;

import java.util.List;
import java.util.Optional;

public interface ArticuloDAO {
    List<Articulo> obtenerTodos() throws PersistenciaException;
    Optional<Articulo> buscarPorCodigo(String codigo) throws PersistenciaException;
    void insertar(Articulo articulo) throws PersistenciaException;
    void actualizar(Articulo articulo) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}