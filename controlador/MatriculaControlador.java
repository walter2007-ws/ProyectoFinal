package controlador;

import dao.MatriculaDAO;
import dao.IMatriculaDAO;
import modelo.Matricula;
import java.util.List;

public class MatriculaControlador {
    private IMatriculaDAO dao;

    public MatriculaControlador() {
        dao = new MatriculaDAO();
    }

    public void guardar(Matricula m) {
        dao.guardar(m);
    }

    public void actualizar(Matricula m) {
        dao.actualizar(m);
    }

    public void eliminar(String id) {
        dao.eliminar(id);
    }

    public List<Matricula> listar() {
        return dao.listar();
    }

    public List<Matricula> listarPorEstudiante(String estudianteId) {
        return dao.listarPorEstudiante(estudianteId);
    }

    public List<Matricula> listarPorAsignatura(String asignaturaId) {
        return dao.listarPorAsignatura(asignaturaId);
    }
}
