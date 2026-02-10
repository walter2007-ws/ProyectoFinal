package controlador;

import dao.AsignaturaDAO;
import dao.IAsignaturaDAO;
import modelo.Asignatura;
import java.util.List;

public class AsignaturaControlador {
    private IAsignaturaDAO dao;

    public AsignaturaControlador() {
        dao = new AsignaturaDAO();
    }

    public void guardar(Asignatura a) {
        dao.guardar(a);
    }

    public void actualizar(Asignatura a) {
        dao.actualizar(a);
    }

    public void eliminar(String id) {
        dao.eliminar(id);
    }

    public List<Asignatura> listar() {
        return dao.listar();
    }

    public List<Asignatura> listarPorCarrera(String carrera) {
        return dao.listarPorCarrera(carrera);
    }

    public List<Asignatura> listarPorDepartamento(String departamento) {
        return dao.listarPorDepartamento(departamento);
    }
}
