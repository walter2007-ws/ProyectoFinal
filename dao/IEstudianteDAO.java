package dao;

import java.util.List;
import modelo.Estudiante;

public interface IEstudianteDAO {
    void guardar(Estudiante e);
    void actualizar(Estudiante e);
    void eliminar(String id);
    List<Estudiante> listar();
}
