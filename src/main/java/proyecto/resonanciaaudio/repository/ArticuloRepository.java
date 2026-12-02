package proyecto.resonanciaaudio.repository;


import proyecto.resonanciaaudio.dao.ArticuloDAO;
import proyecto.resonanciaaudio.dao.PersistenciaException;
import proyecto.resonanciaaudio.modelo.Articulo;
import proyecto.resonanciaaudio.modelo.EquipoSonido;
import proyecto.resonanciaaudio.modelo.EstadoArticulo;
import proyecto.resonanciaaudio.modelo.Instrumento;

import java.util.List;

public class ArticuloRepository {
    private static final int MAX_ARTICULOS_POR_CLIENTE = 4;
    private static final int MAX_ACTIVOS_POR_TIPO = 6;

    private final ArticuloDAO articuloDAO;

    public ArticuloRepository(ArticuloDAO articuloDAO) {
        this.articuloDAO = articuloDAO;
    }

    public void registrarArticulo(Articulo articulo) throws PersistenciaException {
        validarArticulo(articulo, true);

        int cantidadCliente = articuloDAO.contarArticulosPorCliente(articulo.getCliente().getIdCliente());
        if (cantidadCliente >= MAX_ARTICULOS_POR_CLIENTE) {
            throw new PersistenciaException("El cliente ya alcanzó el límite máximo de 4 artículos.");
        }

        String tipoDb = (articulo instanceof Instrumento) ? "INSTRUMENTO" : "EQUIPO_SONIDO";
        int activosTipo = articuloDAO.contarActivosPorTipo(tipoDb);
        if (activosTipo >= MAX_ACTIVOS_POR_TIPO) {
            String nombreTipo = (articulo instanceof Instrumento) ? "instrumentos" : "equipos de sonido";
            throw new PersistenciaException("Se alcanzó la capacidad máxima de 6 " + nombreTipo + " activos (no entregados).");
        }

        articulo.setEstado(EstadoArticulo.COTIZADO);
        articuloDAO.insertar(articulo);
    }

    public void actualizarArticulo(Articulo articulo) throws PersistenciaException {
        validarArticulo(articulo, false);
        if (!articuloDAO.actualizar(articulo)) {
            throw new PersistenciaException("No se encontró el artículo con código " + articulo.getCodigo() + " para actualizar.");
        }
    }

    public void avanzarEstadoArticulo(Articulo articulo) throws PersistenciaException {
        if (articulo == null) {
            throw new PersistenciaException("Debe seleccionar un artículo.");
        }
        if (articulo.getEstado() == EstadoArticulo.ENTREGADO) {
            throw new PersistenciaException("El artículo ya se encuentra en estado Entregado.");
        }
        articulo.avanzarEstado();
        articuloDAO.actualizar(articulo);
    }

    public void eliminarArticulo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new PersistenciaException("Debe seleccionar un artículo válido para eliminar.");
        }
        if (!articuloDAO.eliminar(codigo)) {
            throw new PersistenciaException("No se pudo eliminar el artículo " + codigo + ".");
        }
    }

    public List<Articulo> listarTodos() throws PersistenciaException {
        return articuloDAO.listarTodos();
    }

    private void validarArticulo(Articulo articulo, boolean esNuevo) throws PersistenciaException {
        if (articulo == null) {
            throw new PersistenciaException("Los datos del artículo son obligatorios.");
        }
        if (articulo.getCodigo() == null || !articulo.getCodigo().matches("^AUD-[0-9]{3}$")) {
            throw new PersistenciaException("El código debe tener el formato AUD-001.");
        }
        if (esNuevo && articuloDAO.buscarPorCodigo(articulo.getCodigo()).isPresent()) {
            throw new PersistenciaException("El código " + articulo.getCodigo() + " ya existe. No se puede repetir.");
        }
        if (articulo.getMarca() == null || articulo.getMarca().trim().isEmpty()) {
            throw new PersistenciaException("La marca es obligatoria.");
        }
        if (articulo.getModelo() == null || articulo.getModelo().trim().isEmpty()) {
            throw new PersistenciaException("El modelo es obligatorio.");
        }
        if (articulo.getPrecioBase() < 1000 || articulo.getPrecioBase() > 2000000) {
            throw new PersistenciaException("El precio base debe estar entre $1.000 y $2.000.000.");
        }
        if (articulo.getCliente() == null || articulo.getCliente().getIdCliente() <= 0) {
            throw new PersistenciaException("Debe asociar un cliente válido al artículo.");
        }

        if (articulo instanceof Instrumento inst) {
            if (inst.getCantidadCuerdasOTeclas() < 4 || inst.getCantidadCuerdasOTeclas() > 88) {
                throw new PersistenciaException("La cantidad de cuerdas o teclas debe estar entre 4 y 88.");
            }
        } else if (articulo instanceof EquipoSonido eq) {
            if (eq.getPotenciaWatts() < 10 || eq.getPotenciaWatts() > 5000) {
                throw new PersistenciaException("La potencia debe estar entre 10 y 5.000 W.");
            }
            if (eq.getCantidadCanales() < 1 || eq.getCantidadCanales() > 16) {
                throw new PersistenciaException("La cantidad de canales debe estar entre 1 y 16.");
            }
        }
    }
}