package dao;

import java.util.List;
import modelo.Asignatura;

public interface IAsignaturaDAO {
    void guardar(Asignatura a);
    void actualizar(Asignatura a);
    void eliminar(String id);
    List<Asignatura> listar();
    List<Asignatura> listarPorCarrera(String carrera);
    List<Asignatura> listarPorDepartamento(String departamento);
}
