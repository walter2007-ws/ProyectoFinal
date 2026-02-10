package dao;

import java.util.List;
import modelo.Matricula;

public interface IMatriculaDAO {
    void guardar(Matricula m);
    void actualizar(Matricula m);
    void eliminar(String id);
    List<Matricula> listar();
    List<Matricula> listarPorEstudiante(String estudianteId);
    List<Matricula> listarPorAsignatura(String asignaturaId);
}
