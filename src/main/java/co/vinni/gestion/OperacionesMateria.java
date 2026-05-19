package co.vinni.gestion;

import co.vinni.entidades.Materia;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OperacionesMateria implements OperacionesGeneric<Materia> {

    @Override
    public void crear(Materia entidad) {
        String sql = "INSERT INTO materias (nombre, codigo, creditos, estudiante_id) VALUES (?, ?, ?, ?)";

        try (Connection con = GestorConexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, entidad.getNombre());
            ps.setString(2, entidad.getCodigo());
            ps.setInt   (3, entidad.getCreditos());
            ps.setLong  (4, entidad.getEstudianteId());
            ps.executeUpdate();
            System.out.println("Materia registrada: " + entidad.getNombre());

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Error al crear materia: " + e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<Materia> obtenerTodos() {
        List<Materia> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, codigo, creditos, estudiante_id FROM materias ORDER BY nombre";

        try (Connection con = GestorConexion.obtenerConexion();
             Statement stmt = con.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(Materia.builder()
                        .id(rs.getLong("id"))
                        .nombre(rs.getString("nombre"))
                        .codigo(rs.getString("codigo"))
                        .creditos(rs.getInt("creditos"))
                        .estudianteId(rs.getLong("estudiante_id"))
                        .build());
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Error al obtener materias: " + e.getMessage());
        }
        return lista;
    }

    /** Obtiene solo las materias de un estudiante específico */
    public List<Materia> obtenerPorEstudiante(Long estudianteId) {
        List<Materia> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, codigo, creditos, estudiante_id FROM materias WHERE estudiante_id = ?";

        try (Connection con = GestorConexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, estudianteId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(Materia.builder()
                        .id(rs.getLong("id"))
                        .nombre(rs.getString("nombre"))
                        .codigo(rs.getString("codigo"))
                        .creditos(rs.getInt("creditos"))
                        .estudianteId(rs.getLong("estudiante_id"))
                        .build());
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Error al obtener materias del estudiante: " + e.getMessage());
        }
        return lista;
    }
}
