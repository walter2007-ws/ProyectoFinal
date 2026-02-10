package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;
import modelo.Estudiante;
import org.bson.types.ObjectId;

public class EstudianteDAO implements IEstudianteDAO {

    private MongoCollection<Document> collection;

    public EstudianteDAO() {
        MongoDatabase db = ConexionMongo.getDatabase();
        collection = db.getCollection("Estudiantes");
    }

    @Override
    public void guardar(Estudiante e) {
        Document doc = new Document("cedula", e.getCedula())
                .append("nombre", e.getNombre())
                .append("correo", e.getCorreo())
                .append("carrera", e.getCarrera());

        collection.insertOne(doc);
    }

    @Override
    public void actualizar(Estudiante e) {
        Document filtro = new Document("_id", new ObjectId(e.getId()));

        Document datos = new Document("cedula", e.getCedula())
                .append("nombre", e.getNombre())
                .append("correo", e.getCorreo())
                .append("carrera", e.getCarrera());

        Document update = new Document("$set", datos);

        collection.updateOne(filtro, update);
    }

    @Override
    public void eliminar(String id) {
        collection.deleteOne(new Document("_id", new ObjectId(id)));
    }

    @Override
    public List<Estudiante> listar() {

        List<Estudiante> lista = new ArrayList<>();

        for (Document doc : collection.find()) {

            Estudiante e = new Estudiante(
                    doc.getString("cedula"),
                    doc.getString("nombre"),
                    doc.getString("correo"),
                    doc.getString("carrera")
            );
            e.setId(doc.getObjectId("_id").toString());
            lista.add(e);
        }
        return lista;
    }

}
