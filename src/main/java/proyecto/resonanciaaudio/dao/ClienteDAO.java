package proyecto.resonanciaaudio.dao;


import proyecto.resonanciaaudio.modelo.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    Cliente insertar(Cliente cliente) throws PersistenciaException;
    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;
    Optional<Cliente> buscarPorId(int idCliente) throws PersistenciaException;
    List<Cliente> listarTodos() throws PersistenciaException;
    boolean actualizar(Cliente cliente) throws PersistenciaException;
    boolean eliminar(int idCliente) throws PersistenciaException;
}
