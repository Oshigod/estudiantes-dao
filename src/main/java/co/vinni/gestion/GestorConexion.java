package co.vinni.gestion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class GestorConexion {

    // ── Cambia aquí: "LOCAL" o "NUBE" ────────────────────────
    private static final String MODO = "NUBE";

    // ── Configuración LOCAL (H2) ──────────────────────────────
    private static final String URL_LOCAL     = "jdbc:h2:./estudiantes";
    private static final String USUARIO_LOCAL = "admin";
    private static final String CLAVE_LOCAL   = "12345";

    // ── Configuración NUBE (PostgreSQL / Supabase) ────────────
    // Reemplaza con los datos de tu proyecto en Supabase:
    //   Host:     db.xxxxxxxxxxxx.supabase.co
    //   Puerto:   5432
    //   BD:       postgres
    //   Usuario:  postgres
    //   Clave:    la que pusiste al crear el proyecto

    private static final String URL_NUBE     = "jdbc:postgresql://db.crfjnegvgjmmazzbllre.supabase.co:5432/postgres";
    private static final String USUARIO_NUBE = "postgres";
    private static final String CLAVE_NUBE   = "123BasedeDatos!";

    // ─────────────────────────────────────────────────────────

    public static Connection obtenerConexion() throws ClassNotFoundException, SQLException {
        if (MODO.equals("NUBE")) {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL_NUBE, USUARIO_NUBE, CLAVE_NUBE);
        } else {
            Class.forName("org.h2.Driver");
            return DriverManager.getConnection(URL_LOCAL, USUARIO_LOCAL, CLAVE_LOCAL);
        }
    }

    /**
     * Crea las tablas ESTUDIANTES y MATERIAS si no existen.
     * Se llama una vez al iniciar la aplicación.
     */
    public static void inicializarBaseDeDatos() {
        // H2 usa IDENTITY, PostgreSQL usa SERIAL — elegimos según modo
        boolean esNube = MODO.equals("NUBE");

        String sqlEstudiantes = esNube
            ? "CREATE TABLE IF NOT EXISTS estudiantes (" +
              "id SERIAL PRIMARY KEY, " +
              "nombre VARCHAR(100) NOT NULL, " +
              "identificacion BIGINT NOT NULL UNIQUE, " +
              "email VARCHAR(150))"
            : "CREATE TABLE IF NOT EXISTS estudiantes (" +
              "id INT AUTO_INCREMENT PRIMARY KEY, " +
              "nombre VARCHAR(100) NOT NULL, " +
              "identificacion BIGINT NOT NULL UNIQUE, " +
              "email VARCHAR(150))";

        String sqlMaterias = esNube
            ? "CREATE TABLE IF NOT EXISTS materias (" +
              "id SERIAL PRIMARY KEY, " +
              "nombre VARCHAR(100) NOT NULL, " +
              "codigo VARCHAR(20) NOT NULL, " +
              "creditos INT NOT NULL, " +
              "estudiante_id INT REFERENCES estudiantes(id))"
            : "CREATE TABLE IF NOT EXISTS materias (" +
              "id INT AUTO_INCREMENT PRIMARY KEY, " +
              "nombre VARCHAR(100) NOT NULL, " +
              "codigo VARCHAR(20) NOT NULL, " +
              "creditos INT NOT NULL, " +
              "estudiante_id INT REFERENCES estudiantes(id))";

        try (Connection conn = obtenerConexion();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlEstudiantes);
            stmt.execute(sqlMaterias);
            System.out.println("Tablas verificadas/creadas en modo: " + MODO);
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Error al inicializar BD: " + e.getMessage());
        }
    }
}
