package modelo;

public class AsignacionDocente {
    private String id;
    private String docenteId;
    private String docenteNombre;
    private String asignaturaId;
    private String asignaturaNombre;

    public AsignacionDocente() {
    }

    public AsignacionDocente(String docenteId, String docenteNombre, String asignaturaId, String asignaturaNombre) {
        this.docenteId = docenteId;
        this.docenteNombre = docenteNombre;
        this.asignaturaId = asignaturaId;
        this.asignaturaNombre = asignaturaNombre;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDocenteId() {
        return docenteId;
    }

    public void setDocenteId(String docenteId) {
        this.docenteId = docenteId;
    }

    public String getDocenteNombre() {
        return docenteNombre;
    }

    public void setDocenteNombre(String docenteNombre) {
        this.docenteNombre = docenteNombre;
    }

    public String getAsignaturaId() {
        return asignaturaId;
    }

    public void setAsignaturaId(String asignaturaId) {
        this.asignaturaId = asignaturaId;
    }

    public String getAsignaturaNombre() {
        return asignaturaNombre;
    }

    public void setAsignaturaNombre(String asignaturaNombre) {
        this.asignaturaNombre = asignaturaNombre;
    }
}
