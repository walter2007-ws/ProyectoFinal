package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;
import modelo.Docente;

public class DocenteDAO implements IDocenteDAO {

    private MongoCollection<Document> collection;

    public DocenteDAO() {
        MongoDatabase db = ConexionMongo.getDatabase();
        collection = db.getCollection("Docentes");
    }

    @Override
    public void guardar(Docente d) {
        Document doc = new Document("cedula", d.getCedula())
                .append("nombre", d.getNombre())
                .append("correo", d.getCorreo())
                .append("titulo", d.getTitulo());

        collection.insertOne(doc);
    }

    @Override
    public void actualizar(Docente d) {
        Document filtro = new Document("_id", new ObjectId(d.getId()));

        Document datos = new Document("cedula", d.getCedula())
                .append("nombre", d.getNombre())
                .append("correo", d.getCorreo())
                .append("titulo", d.getTitulo());

        Document update = new Document("$set", datos);

        collection.updateOne(filtro, update);
    }

    @Override
    public void eliminar(Docente d) {
        collection.deleteOne(new Document("_id", new ObjectId(d.getId())));
    }

    @Override
    public List<Docente> listar() {
        List<Docente> lista = new ArrayList<>();

        for (Document doc : collection.find()) {
            Docente d = new Docente(
                    doc.getString("cedula"),
                    doc.getString("nombre"),
                    doc.getString("correo"),
                    doc.getString("titulo")
            );
            d.setId(doc.getObjectId("_id").toString());
            lista.add(d);
        }
        return lista;
    }
}
