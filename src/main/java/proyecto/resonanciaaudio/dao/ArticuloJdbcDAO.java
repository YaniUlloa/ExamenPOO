package proyecto.resonanciaaudio.dao;

import proyecto.resonanciaaudio.conexion.ConexionBD;
import proyecto.resonanciaaudio.modelo.Articulo;
import proyecto.resonanciaaudio.modelo.EquipoSonido;
import proyecto.resonanciaaudio.modelo.Instrumento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ArticuloJdbcDAO implements ArticuloDAO {

    private static final int TIPO_INSTRUMENTO = 1;
    private static final int TIPO_EQUIPO_SONIDO = 2;

    @Override
    public List<Articulo> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT * FROM articulo ORDER BY id";
        List<Articulo> articulos = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int tipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo");
                String marca = rs.getString("marca");
                int precioBase = rs.getInt("precio_base");
                String estado = rs.getString("estado");

                Articulo articulo;
                if (tipo == TIPO_INSTRUMENTO) {
                    articulo = new Instrumento(
                            codigo,
                            marca,
                            precioBase,
                            estado,
                            rs.getInt("cuerdas_o_teclas"),
                            rs.getBoolean("incluye_estuche")
                    );
                } else if (tipo == TIPO_EQUIPO_SONIDO) {
                    articulo = new EquipoSonido(
                            codigo,
                            marca,
                            precioBase,
                            estado,
                            rs.getInt("potencia_watts"),
                            rs.getInt("cantidad_canales")
                    );
                } else {
                    throw new SQLException("Tipo de artículo desconocido");
                }
                articulo.setId(rs.getInt("id"));
                articulos.add(articulo);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los artículos desde la base de datos.", e);
        }

        return articulos;
    }

    @Override
    public void insertar(Articulo articulo) throws PersistenciaException {
        String sql = "INSERT INTO articulo(id_tipo, codigo, marca, precio_base, estado, cuerdas_o_teclas, incluye_estuche, potencia_watts, cantidad_canales) " +
                "VALUES(?,?,?,?,?,?,?,?,?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(2, articulo.getCodigo());
            ps.setString(3, articulo.getMarca());
            ps.setInt(4, articulo.getPrecioBase());
            ps.setString(5, articulo.getEstado());

            if (Instrumento.TIPO.equals(articulo.getTipo())) {
                Instrumento inst = (Instrumento) articulo;
                ps.setInt(1, TIPO_INSTRUMENTO);
                ps.setInt(6, inst.getCuerdasOTeclas());
                ps.setBoolean(7, inst.isIncluyeEstuche());
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.INTEGER);
            } else if (EquipoSonido.TIPO.equals(articulo.getTipo())) {
                EquipoSonido eq = (EquipoSonido) articulo;
                ps.setInt(1, TIPO_EQUIPO_SONIDO);
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.BOOLEAN);
                ps.setInt(8, eq.getPotenciaWatts());
                ps.setInt(9, eq.getCantidadCanales());
            } else {
                throw new SQLException("Tipo de artículo desconocido.");
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el artículo en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Articulo articulo) throws PersistenciaException {
        String sql = "UPDATE articulo SET id_tipo = ?, codigo = ?, marca = ?, precio_base = ?, estado = ?, " +
                "cuerdas_o_teclas = ?, incluye_estuche = ?, potencia_watts = ?, cantidad_canales = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(2, articulo.getCodigo());
            ps.setString(3, articulo.getMarca());
            ps.setInt(4, articulo.getPrecioBase());
            ps.setString(5, articulo.getEstado());

            if (Instrumento.TIPO.equals(articulo.getTipo())) {
                Instrumento inst = (Instrumento) articulo;
                ps.setInt(1, TIPO_INSTRUMENTO);
                ps.setInt(6, inst.getCuerdasOTeclas());
                ps.setBoolean(7, inst.isIncluyeEstuche());
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.INTEGER);
            } else if (EquipoSonido.TIPO.equals(articulo.getTipo())) {
                EquipoSonido eq = (EquipoSonido) articulo;
                ps.setInt(1, TIPO_EQUIPO_SONIDO);
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.BOOLEAN);
                ps.setInt(8, eq.getPotenciaWatts());
                ps.setInt(9, eq.getCantidadCanales());
            } else {
                throw new SQLException("Tipo de artículo desconocido.");
            }

            ps.setInt(10, articulo.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo actualizar el artículo, el registro ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el artículo en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM articulo WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo eliminar el artículo, el registro ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el artículo en la base de datos.", e);
        }
    }
}