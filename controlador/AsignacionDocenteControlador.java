package controlador;

import dao.AsignacionDocenteDAO;
import dao.IAsignacionDocenteDAO;
import modelo.AsignacionDocente;
import java.util.List;

public class AsignacionDocenteControlador {
    private IAsignacionDocenteDAO dao;

    public AsignacionDocenteControlador() {
        dao = new AsignacionDocenteDAO();
    }

    public void guardar(AsignacionDocente ad) {
        dao.guardar(ad);
    }

    public void eliminar(String id) {
        dao.eliminar(id);
    }

    public List<AsignacionDocente> listar() {
        return dao.listar();
    }

    public List<AsignacionDocente> listarPorDocente(String docenteId) {
        return dao.listarPorDocente(docenteId);
    }

    public List<AsignacionDocente> listarPorAsignatura(String asignaturaId) {
        return dao.listarPorAsignatura(asignaturaId);
    }
}
