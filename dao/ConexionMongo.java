package dao;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class ConexionMongo {

    private static final String URI = "mongodb://localhost:27017";
    private static final String DATABASE = "ProyectoFinal";

    
    private static MongoDatabase database;
    
    static{
        MongoClient client = MongoClients.create(URI);
        database = client.getDatabase(DATABASE);
    }

    public static MongoDatabase getDatabase() {
        return database;
    }
}
