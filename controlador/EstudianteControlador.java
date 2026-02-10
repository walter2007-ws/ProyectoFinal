
package controlador;

import dao.EstudianteDAO;
import dao.IEstudianteDAO;
import modelo.Estudiante;
import java.util.List;

public class EstudianteControlador {
    private IEstudianteDAO dao;

    public EstudianteControlador() {
        dao = new EstudianteDAO();
    }

    public void guardar(Estudiante e) {
        dao.guardar(e);
    }

    public void actualizar(Estudiante e) {
        dao.actualizar(e);
    }

    public void eliminar(String id) {
        dao.eliminar(id);
    }

    public List<Estudiante> listar() {
        return dao.listar();
    }
}
