package co.vinni.entidades;

/**
 * Transfer Object: Materia.
 * Cada materia pertenece a un Estudiante (relación muchos-a-uno).
 */
public class Materia {

    private Long   id;
    private String nombre;
    private String codigo;
    private int    creditos;
    private Long   estudianteId; // clave foránea → ESTUDIANTES.id

    public Materia() {}

    public Materia(Long id, String nombre, String codigo, int creditos, Long estudianteId) {
        this.id           = id;
        this.nombre       = nombre;
        this.codigo       = codigo;
        this.creditos     = creditos;
        this.estudianteId = estudianteId;
    }

    // Getters
    public Long   getId()           { return id; }
    public String getNombre()       { return nombre; }
    public String getCodigo()       { return codigo; }
    public int    getCreditos()     { return creditos; }
    public Long   getEstudianteId() { return estudianteId; }

    // Setters
    public void setId(Long id)                     { this.id = id; }
    public void setNombre(String nombre)           { this.nombre = nombre; }
    public void setCodigo(String codigo)           { this.codigo = codigo; }
    public void setCreditos(int creditos)          { this.creditos = creditos; }
    public void setEstudianteId(Long estudianteId) { this.estudianteId = estudianteId; }

    @Override
    public String toString() {
        return nombre + " [" + codigo + "] - " + creditos + " créditos";
    }

    // --- Builder ---
    public static MateriaBuilder builder() { return new MateriaBuilder(); }

    public static class MateriaBuilder {
        private Long   id;
        private String nombre;
        private String codigo;
        private int    creditos;
        private Long   estudianteId;

        public MateriaBuilder id(Long id)                     { this.id = id; return this; }
        public MateriaBuilder nombre(String nombre)           { this.nombre = nombre; return this; }
        public MateriaBuilder codigo(String codigo)           { this.codigo = codigo; return this; }
        public MateriaBuilder creditos(int creditos)          { this.creditos = creditos; return this; }
        public MateriaBuilder estudianteId(Long estudianteId) { this.estudianteId = estudianteId; return this; }

        public Materia build() { return new Materia(id, nombre, codigo, creditos, estudianteId); }
    }
}
