package dao;

import java.util.List;
import modelo.Calificacion;

public interface ICalificacionDAO {
    void guardar(Calificacion c);
    void actualizar(Calificacion c);
    void eliminar(String id);
    List<Calificacion> listar();
    List<Calificacion> listarPorEstudiante(String estudianteId);
    List<Calificacion> listarPorAsignatura(String asignaturaId);
    double calcularPromedio(String estudianteId);
}
