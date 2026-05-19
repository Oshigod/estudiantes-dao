package co.vinni.entidades;

/**
 * Transfer Object: Estudiante.
 * Incluye Builder manual (equivalente a @Builder de Lombok).
 */
public class Estudiante {

    private Long   id;
    private String nombre;
    private Long   identificacion;
    private String email;

    public Estudiante() {}

    public Estudiante(Long id, String nombre, Long identificacion, String email) {
        this.id             = id;
        this.nombre         = nombre;
        this.identificacion = identificacion;
        this.email          = email;
    }

    // Getters
    public Long   getId()             { return id; }
    public String getNombre()         { return nombre; }
    public Long   getIdentificacion() { return identificacion; }
    public String getEmail()          { return email; }

    // Setters
    public void setId(Long id)                         { this.id = id; }
    public void setNombre(String nombre)               { this.nombre = nombre; }
    public void setIdentificacion(Long identificacion) { this.identificacion = identificacion; }
    public void setEmail(String email)                 { this.email = email; }

    @Override
    public String toString() {
        return nombre + " (" + identificacion + ")";
    }

    // --- Builder ---
    public static EstudianteBuilder builder() { return new EstudianteBuilder(); }

    public static class EstudianteBuilder {
        private Long   id;
        private String nombre;
        private Long   identificacion;
        private String email;

        public EstudianteBuilder id(Long id)                         { this.id = id; return this; }
        public EstudianteBuilder nombre(String nombre)               { this.nombre = nombre; return this; }
        public EstudianteBuilder identificacion(Long identificacion) { this.identificacion = identificacion; return this; }
        public EstudianteBuilder email(String email)                 { this.email = email; return this; }

        public Estudiante build() { return new Estudiante(id, nombre, identificacion, email); }
    }
}
