import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class DBConnection {
    private static String DB = "mongodb+srv://raneem123:123@cluster0.on8gxao.mongodb.net/?appName=Cluster0";
    private static String DB_Name = "BakeryDatabase";
    private static MongoClient client;

    public static MongoDatabase getConnection() {
        if (client == null) {
            client = MongoClients.create(DB);
        }
        return client.getDatabase(DB_Name);
    }

}