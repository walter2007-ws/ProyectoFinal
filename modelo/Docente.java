package modelo;

public class Docente {
    private String id;
    private String cedula;
    private String nombre;
    private String correo;
    private String titulo;

    public Docente() {
    }

    public Docente(String cedula, String nombre, String correo, String titulo) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.correo = correo;
        this.titulo = titulo;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    @Override
    public String toString() {
        return nombre; // Para mostrar en ComboBox
    }
}
