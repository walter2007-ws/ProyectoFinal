package modelo;

public class Calificacion {
    private String id;
    private String estudianteId;
    private String estudianteNombre;
    private String estudianteCedula;
    private String estudianteCarrera;
    private String asignaturaId;
    private String asignaturaNombre;
    private String periodo;
    private double nota;
    private String fecha;

    public Calificacion() {
    }

    public Calificacion(String estudianteId, String estudianteNombre, String estudianteCedula,
                       String estudianteCarrera, String asignaturaId, String asignaturaNombre, 
                       String periodo, double nota, String fecha) {
        this.estudianteId = estudianteId;
        this.estudianteNombre = estudianteNombre;
        this.estudianteCedula = estudianteCedula;
        this.estudianteCarrera = estudianteCarrera;
        this.asignaturaId = asignaturaId;
        this.asignaturaNombre = asignaturaNombre;
        this.periodo = periodo;
        this.nota = nota;
        this.fecha = fecha;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEstudianteId() {
        return estudianteId;
    }

    public void setEstudianteId(String estudianteId) {
        this.estudianteId = estudianteId;
    }

    public String getEstudianteNombre() {
        return estudianteNombre;
    }

    public void setEstudianteNombre(String estudianteNombre) {
        this.estudianteNombre = estudianteNombre;
    }

    public String getEstudianteCedula() {
        return estudianteCedula;
    }

    public void setEstudianteCedula(String estudianteCedula) {
        this.estudianteCedula = estudianteCedula;
    }

    public String getEstudianteCarrera() {
        return estudianteCarrera;
    }

    public void setEstudianteCarrera(String estudianteCarrera) {
        this.estudianteCarrera = estudianteCarrera;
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

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public double getNota() {
        return nota;
    }

    public void setNota(double nota) {
        this.nota = nota;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
}
