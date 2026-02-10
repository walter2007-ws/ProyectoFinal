package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;
import modelo.Matricula;

public class MatriculaDAO implements IMatriculaDAO {

    private MongoCollection<Document> collection;

    public MatriculaDAO() {
        MongoDatabase db = ConexionMongo.getDatabase();
        collection = db.getCollection("Matriculas");
    }

    @Override
    public void guardar(Matricula m) {
        Document doc = new Document("estudianteId", m.getEstudianteId())
                .append("estudianteNombre", m.getEstudianteNombre())
                .append("asignaturaId", m.getAsignaturaId())
                .append("asignaturaNombre", m.getAsignaturaNombre())
                .append("periodo", m.getPeriodo())
                .append("estado", m.getEstado())
                .append("fecha", m.getFecha());

        collection.insertOne(doc);
    }

    @Override
    public void actualizar(Matricula m) {
        Document filtro = new Document("_id", new ObjectId(m.getId()));

        Document datos = new Document("estudianteId", m.getEstudianteId())
                .append("estudianteNombre", m.getEstudianteNombre())
                .append("asignaturaId", m.getAsignaturaId())
                .append("asignaturaNombre", m.getAsignaturaNombre())
                .append("periodo", m.getPeriodo())
                .append("estado", m.getEstado())
                .append("fecha", m.getFecha());

        Document update = new Document("$set", datos);

        collection.updateOne(filtro, update);
    }

    @Override
    public void eliminar(String id) {
        collection.deleteOne(new Document("_id", new ObjectId(id)));
    }

    @Override
    public List<Matricula> listar() {
        List<Matricula> lista = new ArrayList<>();

        for (Document doc : collection.find()) {
            Matricula m = new Matricula(
                    doc.getString("estudianteId"),
                    doc.getString("estudianteNombre"),
                    doc.getString("asignaturaId"),
                    doc.getString("asignaturaNombre"),
                    doc.getString("periodo"),
                    doc.getString("estado"),
                    doc.getString("fecha")
            );
            m.setId(doc.getObjectId("_id").toString());
            lista.add(m);
        }
        return lista;
    }

    @Override
    public List<Matricula> listarPorEstudiante(String estudianteId) {
        List<Matricula> lista = new ArrayList<>();
        Document filtro = new Document("estudianteId", estudianteId);

        for (Document doc : collection.find(filtro)) {
            Matricula m = new Matricula(
                    doc.getString("estudianteId"),
                    doc.getString("estudianteNombre"),
                    doc.getString("asignaturaId"),
                    doc.getString("asignaturaNombre"),
                    doc.getString("periodo"),
                    doc.getString("estado"),
                    doc.getString("fecha")
            );
            m.setId(doc.getObjectId("_id").toString());
            lista.add(m);
        }
        return lista;
    }

    @Override
    public List<Matricula> listarPorAsignatura(String asignaturaId) {
        List<Matricula> lista = new ArrayList<>();
        Document filtro = new Document("asignaturaId", asignaturaId);

        for (Document doc : collection.find(filtro)) {
            Matricula m = new Matricula(
                    doc.getString("estudianteId"),
                    doc.getString("estudianteNombre"),
                    doc.getString("asignaturaId"),
                    doc.getString("asignaturaNombre"),
                    doc.getString("periodo"),
                    doc.getString("estado"),
                    doc.getString("fecha")
            );
            m.setId(doc.getObjectId("_id").toString());
            lista.add(m);
        }
        return lista;
    }
}
