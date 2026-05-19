package co.vinni.gestion;

import co.vinni.entidades.Estudiante;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OperacionesEstudiante implements OperacionesGeneric<Estudiante> {

    @Override
    public void crear(Estudiante entidad) {
        String sql = "INSERT INTO estudiantes (nombre, identificacion, email) VALUES (?, ?, ?)";

        try (Connection con = GestorConexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, entidad.getNombre());
            ps.setLong  (2, entidad.getIdentificacion());
            ps.setString(3, entidad.getEmail());
            ps.executeUpdate();
            System.out.println("Estudiante registrado: " + entidad.getNombre());

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Error al crear estudiante: " + e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<Estudiante> obtenerTodos() {
        List<Estudiante> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, identificacion, email FROM estudiantes ORDER BY nombre";

        try (Connection con  = GestorConexion.obtenerConexion();
             Statement stmt  = con.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(Estudiante.builder()
                        .id(rs.getLong("id"))
                        .nombre(rs.getString("nombre"))
                        .identificacion(rs.getLong("identificacion"))
                        .email(rs.getString("email"))
                        .build());
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Error al obtener estudiantes: " + e.getMessage());
        }
        return lista;
    }

    /** Busca un estudiante por su identificación (cédula) */
    public Estudiante buscarPorIdentificacion(Long identificacion) {
        String sql = "SELECT id, nombre, identificacion, email FROM estudiantes WHERE identificacion = ?";

        try (Connection con = GestorConexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, identificacion);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Estudiante.builder()
                        .id(rs.getLong("id"))
                        .nombre(rs.getString("nombre"))
                        .identificacion(rs.getLong("identificacion"))
                        .email(rs.getString("email"))
                        .build();
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Error al buscar estudiante: " + e.getMessage());
        }
        return null;
    }
}
