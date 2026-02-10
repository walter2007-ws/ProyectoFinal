package controlador;

import dao.CalificacionDAO;
import dao.ICalificacionDAO;
import modelo.Calificacion;
import java.util.List;

public class CalificacionControlador {
    private ICalificacionDAO dao;

    public CalificacionControlador() {
        dao = new CalificacionDAO();
    }

    public void guardar(Calificacion c) {
        dao.guardar(c);
    }

    public void actualizar(Calificacion c) {
        dao.actualizar(c);
    }

    public void eliminar(String id) {
        dao.eliminar(id);
    }

    public List<Calificacion> listar() {
        return dao.listar();
    }

    public List<Calificacion> listarPorEstudiante(String estudianteId) {
        return dao.listarPorEstudiante(estudianteId);
    }

    public List<Calificacion> listarPorAsignatura(String asignaturaId) {
        return dao.listarPorAsignatura(asignaturaId);
    }

    public double calcularPromedio(String estudianteId) {
        return dao.calcularPromedio(estudianteId);
    }
}
