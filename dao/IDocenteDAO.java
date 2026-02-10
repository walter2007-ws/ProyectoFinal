package dao;

import java.util.List;
import modelo.Docente;

public interface IDocenteDAO {
    void guardar(Docente d);
    void actualizar(Docente d);
    void eliminar(Docente d);
    List<Docente> listar();
}
