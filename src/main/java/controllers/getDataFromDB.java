package controllers;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;

import org.bson.Document;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

public class getDataFromDB {
    @SuppressWarnings("resource")
    public static void main(String[] args) {
        try {
            MongoClient mongoClient = MongoClients.create("mongodb://PVP123456:PVP123456@localhost:27017/");
            MongoDatabase database = mongoClient.getDatabase("VanPhuFB");
            MongoCollection<org.bson.Document> collection = database.getCollection("UIDGroups");
            FileWriter fileWriter = null;
            fileWriter = new FileWriter("./DataUnique.txt", true);
            Document query = new Document();
            // United States
            // Ukraina
            // France
            // Tong Hop
            // Vietnam
            // Italia
            // Thailand
            // Ethiopia
            // Mexico
            // Peru
            // Indonesia
            // Bồ đào nha
            // Germany
            query.append("Location", "Thailand");
            // query.append("Admins", 9999);
            query.append("Members", new Document("$gt", 9000));
            // query.append("Members", new Document("$gt", 20000));
            // query.append("Admins", new Document("$ne", 0));

            FindIterable<Document> iterable = collection.find(query)
                    .projection(new Document("UID", 1).append("_id", 0));
            MongoCursor<Document> cursor = iterable.iterator();

            // long count = collection.countDocuments(new Document("Location", "Italia"));
            // System.out.println(count + " UID------");
            System.out.println(iterable);
            while (cursor.hasNext()) {
                Document document = cursor.next();
                // System.out.println(document);
                fileWriter.write(document.getString("UID") + "\n");
            }
            fileWriter.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}