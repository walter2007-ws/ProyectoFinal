package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;
import modelo.AsignacionDocente;

public class AsignacionDocenteDAO implements IAsignacionDocenteDAO {

    private MongoCollection<Document> collection;

    public AsignacionDocenteDAO() {
        MongoDatabase db = ConexionMongo.getDatabase();
        collection = db.getCollection("AsignacionesDocentes");
    }

    @Override
    public void guardar(AsignacionDocente ad) {
        Document doc = new Document("docenteId", ad.getDocenteId())
                .append("docenteNombre", ad.getDocenteNombre())
                .append("asignaturaId", ad.getAsignaturaId())
                .append("asignaturaNombre", ad.getAsignaturaNombre());

        collection.insertOne(doc);
    }

    @Override
    public void eliminar(String id) {
        collection.deleteOne(new Document("_id", new ObjectId(id)));
    }

    @Override
    public List<AsignacionDocente> listar() {
        List<AsignacionDocente> lista = new ArrayList<>();

        for (Document doc : collection.find()) {
            AsignacionDocente ad = new AsignacionDocente(
                    doc.getString("docenteId"),
                    doc.getString("docenteNombre"),
                    doc.getString("asignaturaId"),
                    doc.getString("asignaturaNombre")
            );
            ad.setId(doc.getObjectId("_id").toString());
            lista.add(ad);
        }
        return lista;
    }

    @Override
    public List<AsignacionDocente> listarPorDocente(String docenteId) {
        List<AsignacionDocente> lista = new ArrayList<>();
        Document filtro = new Document("docenteId", docenteId);

        for (Document doc : collection.find(filtro)) {
            AsignacionDocente ad = new AsignacionDocente(
                    doc.getString("docenteId"),
                    doc.getString("docenteNombre"),
                    doc.getString("asignaturaId"),
                    doc.getString("asignaturaNombre")
            );
            ad.setId(doc.getObjectId("_id").toString());
            lista.add(ad);
        }
        return lista;
    }

    @Override
    public List<AsignacionDocente> listarPorAsignatura(String asignaturaId) {
        List<AsignacionDocente> lista = new ArrayList<>();
        Document filtro = new Document("asignaturaId", asignaturaId);

        for (Document doc : collection.find(filtro)) {
            AsignacionDocente ad = new AsignacionDocente(
                    doc.getString("docenteId"),
                    doc.getString("docenteNombre"),
                    doc.getString("asignaturaId"),
                    doc.getString("asignaturaNombre")
            );
            ad.setId(doc.getObjectId("_id").toString());
            lista.add(ad);
        }
        return lista;
    }
}
