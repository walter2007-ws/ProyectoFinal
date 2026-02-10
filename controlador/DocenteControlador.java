package controlador;

import dao.DocenteDAO;
import dao.IDocenteDAO;
import modelo.Docente;
import java.util.List;

public class DocenteControlador {
    private IDocenteDAO dao;

    public DocenteControlador() {
        dao = new DocenteDAO();
    }

    public void guardar(Docente d) {
        dao.guardar(d);
    }

    public void actualizar(Docente d) {
        dao.actualizar(d);
    }

    public void eliminar(Docente d) {
        dao.eliminar(d);
    }

    public List<Docente> listar() {
        return dao.listar();
    }
}
