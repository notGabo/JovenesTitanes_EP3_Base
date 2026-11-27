package cl.duoc.titanes.dao;

import cl.duoc.titanes.conexion.ConexionBD;
import cl.duoc.titanes.model.Supernatural;
import cl.duoc.titanes.model.Tecnologico;
import cl.duoc.titanes.model.Titan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TitanDAOImpl implements TitanDAO {
    private static final int TIPO_SUPERNATURAL = 1;
    private static final int TIPO_TECNOLOGICO = 2;

    @Override
    public List<Titan> obtenerTodos() throws PersistenciaException {
        String sql = """
                    SELECT id, id_tipo, alias, edad, nivel_entrenamiento, origen_poder,
                    control_estable, disponible_patrulla, usa_vehiculo_propio
                    FROM titan
                    ORDER BY id
                """;
        List<Titan> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String alias = rs.getString("alias");
                int edad = rs.getInt("edad");
                int nivelEntrenamiento = rs.getInt("nivel_entrenamiento");

                Titan titan;
                if (idTipo == TIPO_SUPERNATURAL) {
                    titan = new Supernatural(
                            alias,
                            edad,
                            nivelEntrenamiento,
                            rs.getString("origen_poder"),
                            rs.getBoolean("control_estable"),
                            rs.getBoolean("disponible_patrulla")
                    );
                } else {
                    titan = new Tecnologico(
                            alias,
                            edad,
                            nivelEntrenamiento,
                            rs.getBoolean("usa_vehiculo_propio")
                    );
                }
                titan.setId(id);
                lista.add(titan);

            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la lista de titanes de la base de datos", e);
        }
    }

    @Override
    public void insertar(Titan titan) throws PersistenciaException {
        String sql = """
                    INSERT INTO titan (id_tipo, alias, edad, nivel_entrenamiento, origen_poder,
                        control_estable, disponible_patrulla, usa_vehiculo_propio)
                    VALUES(?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (titan instanceof Supernatural supernatural) {
                ps.setInt(1, TIPO_SUPERNATURAL);
                ps.setString(2, supernatural.getAlias());
                ps.setInt(3, supernatural.getEdad());
                ps.setInt(4, supernatural.getNivelEntrenamiento());
                ps.setString(5, supernatural.getOrigenPoder());
                ps.setBoolean(6, supernatural.isControlEstable());
                ps.setBoolean(7, supernatural.isDisponiblePatrulla());
                ps.setNull(8, Types.BOOLEAN);
            } else if (titan instanceof Tecnologico tecnologico) {
                ps.setInt(1, TIPO_TECNOLOGICO);
                ps.setString(2, tecnologico.getAlias());
                ps.setInt(3, tecnologico.getEdad());
                ps.setInt(4, tecnologico.getNivelEntrenamiento());
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.BOOLEAN);
                ps.setNull(7, Types.BOOLEAN);
                ps.setBoolean(8, tecnologico.isUsaVehiculoPropio());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    titan.setId(keys.getInt(1));
                } else {
                    throw new PersistenciaException("No se obtuvo el identificador generado del titan");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el nuevo titan en la base de datos");
        }
    }

    @Override
    public void actualizar(Titan titan) throws PersistenciaException {
        String sql = """
                    UPDATE titan 
                    SET id_tipo = ?, alias = ?, edad = ?, nivel_entrenamiento = ?, origen_poder = ?,
                        control_estable = ?, disponible_patrulla = ?, usa_vehiculo_propio = ?
                    WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (titan instanceof Supernatural supernatural) {
                ps.setInt(1, TIPO_SUPERNATURAL);
                ps.setString(2, supernatural.getAlias());
                ps.setInt(3, supernatural.getEdad());
                ps.setInt(4, supernatural.getNivelEntrenamiento());
                ps.setString(5, supernatural.getOrigenPoder());
                ps.setBoolean(6, supernatural.isControlEstable());
                ps.setBoolean(7, supernatural.isDisponiblePatrulla());
                ps.setNull(8, Types.BOOLEAN);
            } else if (titan instanceof Tecnologico tecnologico) {
                ps.setInt(1, TIPO_TECNOLOGICO);
                ps.setString(2, tecnologico.getAlias());
                ps.setInt(3, tecnologico.getEdad());
                ps.setInt(4, tecnologico.getNivelEntrenamiento());
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.BOOLEAN);
                ps.setNull(7, Types.BOOLEAN);
                ps.setBoolean(8, tecnologico.isUsaVehiculoPropio());
            }
            ps.setInt(9, titan.getId());
            ps.executeUpdate();
        } catch (SQLException e){
            throw new PersistenciaException("No se pudo actualizar el titan en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM titan WHERE id = ?";
        try(Connection conn = ConexionBD.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar al titan en la base de datos.", e);
        }
    }
}