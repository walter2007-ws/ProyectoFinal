package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;
import modelo.Asignatura;

public class AsignaturaDAO implements IAsignaturaDAO {

    private MongoCollection<Document> collection;

    public AsignaturaDAO() {
        MongoDatabase db = ConexionMongo.getDatabase();
        collection = db.getCollection("Asignaturas");
    }

    @Override
    public void guardar(Asignatura a) {
        Document doc = new Document("codigo", a.getCodigo())
                .append("nombre", a.getNombre())
                .append("creditos", a.getCreditos())
                .append("departamento", a.getDepartamento())
                .append("carrera", a.getCarrera());

        collection.insertOne(doc);
    }

    @Override
    public void actualizar(Asignatura a) {
        Document filtro = new Document("_id", new ObjectId(a.getId()));

        Document datos = new Document("codigo", a.getCodigo())
                .append("nombre", a.getNombre())
                .append("creditos", a.getCreditos())
                .append("departamento", a.getDepartamento())
                .append("carrera", a.getCarrera());

        Document update = new Document("$set", datos);

        collection.updateOne(filtro, update);
    }

    @Override
    public void eliminar(String id) {
        collection.deleteOne(new Document("_id", new ObjectId(id)));
    }

    @Override
    public List<Asignatura> listar() {
        List<Asignatura> lista = new ArrayList<>();

        for (Document doc : collection.find()) {
            Asignatura a = new Asignatura(
                    doc.getString("codigo"),
                    doc.getString("nombre"),
                    doc.getInteger("creditos"),
                    doc.getString("departamento"),
                    doc.getString("carrera")
            );
            a.setId(doc.getObjectId("_id").toString());
            lista.add(a);
        }
        return lista;
    }

    @Override
    public List<Asignatura> listarPorCarrera(String carrera) {
        List<Asignatura> lista = new ArrayList<>();
        Document filtro = new Document("carrera", carrera);

        for (Document doc : collection.find(filtro)) {
            Asignatura a = new Asignatura(
                    doc.getString("codigo"),
                    doc.getString("nombre"),
                    doc.getInteger("creditos"),
                    doc.getString("departamento"),
                    doc.getString("carrera")
            );
            a.setId(doc.getObjectId("_id").toString());
            lista.add(a);
        }
        return lista;
    }

    @Override
    public List<Asignatura> listarPorDepartamento(String departamento) {
        List<Asignatura> lista = new ArrayList<>();
        Document filtro = new Document("departamento", departamento);

        for (Document doc : collection.find(filtro)) {
            Asignatura a = new Asignatura(
                    doc.getString("codigo"),
                    doc.getString("nombre"),
                    doc.getInteger("creditos"),
                    doc.getString("departamento"),
                    doc.getString("carrera")
            );
            a.setId(doc.getObjectId("_id").toString());
            lista.add(a);
        }
        return lista;
    }
}
