package proyecto.resonanciaaudio.repository;


import proyecto.resonanciaaudio.dao.ClienteDAO;
import proyecto.resonanciaaudio.dao.PersistenciaException;
import proyecto.resonanciaaudio.modelo.Cliente;

import java.util.List;
import java.util.Optional;

public class ClienteRepository {
    private final ClienteDAO clienteDAO;

    public ClienteRepository(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public Cliente registrarOObtenerCliente(String rut, String nombreCompleto, String telefono) throws PersistenciaException {
        validarDatosCliente(rut, nombreCompleto, telefono);

        String rutNormalizado = rut.trim().toUpperCase();
        Optional<Cliente> existente = clienteDAO.buscarPorRut(rutNormalizado);
        if (existente.isPresent()) {
            Cliente c = existente.get();
            c.setNombreCompleto(nombreCompleto.trim());
            c.setTelefono(telefono.trim());
            clienteDAO.actualizar(c);
            return c;
        }

        Cliente nuevo = new Cliente(rutNormalizado, nombreCompleto.trim(), telefono.trim());
        return clienteDAO.insertar(nuevo);
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.listarTodos();
    }

    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            return Optional.empty();
        }
        return clienteDAO.buscarPorRut(rut.trim().toUpperCase());
    }

    public void validarDatosCliente(String rut, String nombreCompleto, String telefono) throws PersistenciaException {
        if (rut == null || !rut.trim().matches("^[0-9]{7,8}-[0-9Kk]$")) {
            throw new PersistenciaException("El RUT debe tener el formato 12345678-5.");
        }
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new PersistenciaException("El nombre del cliente es obligatorio.");
        }
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new PersistenciaException("El teléfono debe tener 9 dígitos.");
        }
    }
}