package proyecto.resonanciaaudio.dao;


import proyecto.resonanciaaudio.conexion.ConexionBD;
import proyecto.resonanciaaudio.modelo.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class ArticuloJdbcDAO implements ArticuloDAO {

    @Override
    public boolean insertar(Articulo articulo) throws PersistenciaException {
        String sqlArticulo = "INSERT INTO articulos (codigo, id_cliente, tipo, marca, modelo, precio_base, estado, precio_final) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlInstrumento = "INSERT INTO detalle_instrumento (codigo_articulo, cuerdas_o_teclas, incluye_estuche) VALUES (?, ?, ?)";
        String sqlEquipo = "INSERT INTO detalle_equipo_sonido (codigo_articulo, potencia_watts, cantidad_canales) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            String tipoDb = (articulo instanceof Instrumento) ? "INSTRUMENTO" : "EQUIPO_SONIDO";

            try (PreparedStatement psArt = conn.prepareStatement(sqlArticulo)) {
                psArt.setString(1, articulo.getCodigo());
                psArt.setInt(2, articulo.getCliente().getIdCliente());
                psArt.setString(3, tipoDb);
                psArt.setString(4, articulo.getMarca());
                psArt.setString(5, articulo.getModelo());
                psArt.setInt(6, articulo.getPrecioBase());
                psArt.setString(7, articulo.getEstado().name());
                psArt.setInt(8, articulo.calcularPrecioFinal());

                if (psArt.executeUpdate() == 0) {
                    throw new PersistenciaException("No se insertó el registro principal del artículo.");
                }
            }

            if (articulo instanceof Instrumento inst) {
                try (PreparedStatement psInst = conn.prepareStatement(sqlInstrumento)) {
                    psInst.setString(1, inst.getCodigo());
                    psInst.setInt(2, inst.getCantidadCuerdasOTeclas());
                    psInst.setBoolean(3, inst.isIncluyeEstuche());
                    psInst.executeUpdate();
                }
            } else if (articulo instanceof EquipoSonido eq) {
                try (PreparedStatement psEq = conn.prepareStatement(sqlEquipo)) {
                    psEq.setString(1, eq.getCodigo());
                    psEq.setInt(2, eq.getPotenciaWatts());
                    psEq.setInt(3, eq.getCantidadCanales());
                    psEq.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new PersistenciaException("Error al revertir transacción: " + ex.getMessage(), ex);
                }
            }
            throw new PersistenciaException("Error al guardar artículo: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
                ConexionBD.cerrarConexion(conn);
            }
        }
    }

    @Override
    public Optional<Articulo> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = """
                SELECT a.codigo, a.tipo, a.marca, a.modelo, a.precio_base, a.estado,
                       c.id_cliente, c.rut, c.nombre_completo, c.telefono,
                       di.cuerdas_o_teclas, di.incluye_estuche,
                       de.potencia_watts, de.cantidad_canales
                FROM articulos a
                INNER JOIN clientes c ON a.id_cliente = c.id_cliente
                LEFT JOIN detalle_instrumento di ON a.codigo = di.codigo_articulo
                LEFT JOIN detalle_equipo_sonido de ON a.codigo = de.codigo_articulo
                WHERE a.codigo = ?
                """;
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearArticulo(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar artículo por código: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Articulo> listarTodos() throws PersistenciaException {
        String sql = """
                SELECT a.codigo, a.tipo, a.marca, a.modelo, a.precio_base, a.estado,
                       c.id_cliente, c.rut, c.nombre_completo, c.telefono,
                       di.cuerdas_o_teclas, di.incluye_estuche,
                       de.potencia_watts, de.cantidad_canales
                FROM articulos a
                INNER JOIN clientes c ON a.id_cliente = c.id_cliente
                LEFT JOIN detalle_instrumento di ON a.codigo = di.codigo_articulo
                LEFT JOIN detalle_equipo_sonido de ON a.codigo = de.codigo_articulo
                ORDER BY a.codigo ASC
                """;
        List<Articulo> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearArticulo(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar artículos: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(Articulo articulo) throws PersistenciaException {
        String sqlArt = "UPDATE articulos SET marca = ?, modelo = ?, precio_base = ?, estado = ?, precio_final = ? WHERE codigo = ?";
        String sqlInst = "UPDATE detalle_instrumento SET cuerdas_o_teclas = ?, incluye_estuche = ? WHERE codigo_articulo = ?";
        String sqlEq = "UPDATE detalle_equipo_sonido SET potencia_watts = ?, cantidad_canales = ? WHERE codigo_articulo = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            int filas;
            try (PreparedStatement psArt = conn.prepareStatement(sqlArt)) {
                psArt.setString(1, articulo.getMarca());
                psArt.setString(2, articulo.getModelo());
                psArt.setInt(3, articulo.getPrecioBase());
                psArt.setString(4, articulo.getEstado().name());
                psArt.setInt(5, articulo.calcularPrecioFinal());
                psArt.setString(6, articulo.getCodigo());
                filas = psArt.executeUpdate();
            }

            if (filas > 0) {
                if (articulo instanceof Instrumento inst) {
                    try (PreparedStatement psInst = conn.prepareStatement(sqlInst)) {
                        psInst.setInt(1, inst.getCantidadCuerdasOTeclas());
                        psInst.setBoolean(2, inst.isIncluyeEstuche());
                        psInst.setString(3, inst.getCodigo());
                        psInst.executeUpdate();
                    }
                } else if (articulo instanceof EquipoSonido eq) {
                    try (PreparedStatement psEq = conn.prepareStatement(sqlEq)) {
                        psEq.setInt(1, eq.getPotenciaWatts());
                        psEq.setInt(2, eq.getCantidadCanales());
                        psEq.setString(3, eq.getCodigo());
                        psEq.executeUpdate();
                    }
                }
            }

            conn.commit();
            return filas > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new PersistenciaException("Error al actualizar artículo: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
                ConexionBD.cerrarConexion(conn);
            }
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM articulos WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar artículo: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarArticulosPorCliente(int idCliente) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM articulos WHERE id_cliente = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar artículos por cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarActivosPorTipo(String tipo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM articulos WHERE tipo = ? AND estado <> 'ENTREGADO'";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar artículos activos por tipo: " + e.getMessage(), e);
        }
    }

    private Articulo mapearArticulo(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int precioBase = rs.getInt("precio_base");
        EstadoArticulo estado = EstadoArticulo.valeOf(rs.getString("estado"));
        String tipo = rs.getString("tipo");

        Articulo articulo;
        if ("INSTRUMENTO".equals(tipo)) {
            articulo = new Instrumento(
                    codigo, marca, modelo, precioBase, estado, cliente,
                    rs.getInt("cuerdas_o_teclas"),
                    rs.getBoolean("incluye_estuche")
            );
        } else {
            articulo = new EquipoSonido(
                    codigo, marca, modelo, precioBase, estado, cliente,
                    rs.getInt("potencia_watts"),
                    rs.getInt("cantidad_canales")
            );
        }
        cliente.agregarArticulo(articulo);
        return articulo;
    }
}
