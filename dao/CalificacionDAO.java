package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;
import modelo.Calificacion;

public class CalificacionDAO implements ICalificacionDAO {

    private MongoCollection<Document> collection;

    public CalificacionDAO() {
        MongoDatabase db = ConexionMongo.getDatabase();
        collection = db.getCollection("HistorialAcademico");
    }

    @Override
    public void guardar(Calificacion c) {
        Document doc = new Document("estudianteId", c.getEstudianteId())
                .append("estudianteNombre", c.getEstudianteNombre())
                .append("estudianteCedula", c.getEstudianteCedula())
                .append("estudianteCarrera", c.getEstudianteCarrera())
                .append("asignaturaId", c.getAsignaturaId())
                .append("asignaturaNombre", c.getAsignaturaNombre())
                .append("periodo", c.getPeriodo())
                .append("nota", c.getNota())
                .append("fecha", c.getFecha());

        collection.insertOne(doc);
    }

    @Override
    public void actualizar(Calificacion c) {
        Document filtro = new Document("_id", new ObjectId(c.getId()));

        Document datos = new Document("estudianteId", c.getEstudianteId())
                .append("estudianteNombre", c.getEstudianteNombre())
                .append("estudianteCedula", c.getEstudianteCedula())
                .append("estudianteCarrera", c.getEstudianteCarrera())
                .append("asignaturaId", c.getAsignaturaId())
                .append("asignaturaNombre", c.getAsignaturaNombre())
                .append("periodo", c.getPeriodo())
                .append("nota", c.getNota())
                .append("fecha", c.getFecha());

        Document update = new Document("$set", datos);

        collection.updateOne(filtro, update);
    }

    @Override
    public void eliminar(String id) {
        collection.deleteOne(new Document("_id", new ObjectId(id)));
    }

    @Override
    public List<Calificacion> listar() {
        List<Calificacion> lista = new ArrayList<>();

        for (Document doc : collection.find()) {
            Calificacion c = new Calificacion(
                    doc.getString("estudianteId"),
                    doc.getString("estudianteNombre"),
                    doc.getString("estudianteCedula"),
                    doc.getString("estudianteCarrera"),
                    doc.getString("asignaturaId"),
                    doc.getString("asignaturaNombre"),
                    doc.getString("periodo"),
                    doc.getDouble("nota"),
                    doc.getString("fecha")
            );
            c.setId(doc.getObjectId("_id").toString());
            lista.add(c);
        }
        return lista;
    }

    @Override
    public List<Calificacion> listarPorEstudiante(String estudianteId) {
        List<Calificacion> lista = new ArrayList<>();
        Document filtro = new Document("estudianteId", estudianteId);

        for (Document doc : collection.find(filtro)) {
            Calificacion c = new Calificacion(
                    doc.getString("estudianteId"),
                    doc.getString("estudianteNombre"),
                    doc.getString("estudianteCedula"),
                    doc.getString("estudianteCarrera"),
                    doc.getString("asignaturaId"),
                    doc.getString("asignaturaNombre"),
                    doc.getString("periodo"),
                    doc.getDouble("nota"),
                    doc.getString("fecha")
            );
            c.setId(doc.getObjectId("_id").toString());
            lista.add(c);
        }
        return lista;
    }

    @Override
    public List<Calificacion> listarPorAsignatura(String asignaturaId) {
        List<Calificacion> lista = new ArrayList<>();
        Document filtro = new Document("asignaturaId", asignaturaId);

        for (Document doc : collection.find(filtro)) {
            Calificacion c = new Calificacion(
                    doc.getString("estudianteId"),
                    doc.getString("estudianteNombre"),
                    doc.getString("estudianteCedula"),
                    doc.getString("estudianteCarrera"),
                    doc.getString("asignaturaId"),
                    doc.getString("asignaturaNombre"),
                    doc.getString("periodo"),
                    doc.getDouble("nota"),
                    doc.getString("fecha")
            );
            c.setId(doc.getObjectId("_id").toString());
            lista.add(c);
        }
        return lista;
    }

    @Override
    public double calcularPromedio(String estudianteId) {
        List<Calificacion> calificaciones = listarPorEstudiante(estudianteId);
        
        if (calificaciones.isEmpty()) {
            return 0.0;
        }
        
        double suma = 0;
        for (Calificacion c : calificaciones) {
            suma += c.getNota();
        }
        
        return suma / calificaciones.size();
    }
}
