package dao;

import java.util.List;
import modelo.AsignacionDocente;

public interface IAsignacionDocenteDAO {
    void guardar(AsignacionDocente ad);
    void eliminar(String id);
    List<AsignacionDocente> listar();
    List<AsignacionDocente> listarPorDocente(String docenteId);
    List<AsignacionDocente> listarPorAsignatura(String asignaturaId);
}
