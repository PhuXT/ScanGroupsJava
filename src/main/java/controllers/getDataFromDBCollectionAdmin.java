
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

public class getDataFromDBCollectionAdmin {
    @SuppressWarnings("resource")
    public static void main(String[] args) {
        try {
            MongoClient mongoClient = MongoClients.create("mongodb://PVP123456:PVP123456@localhost:27017/");
            MongoDatabase database = mongoClient.getDatabase("VanPhuFB");
            MongoCollection<org.bson.Document> collection = database.getCollection("Admins");
            FileWriter fileWriter = null;
            fileWriter = new FileWriter("./DataUnique.txt", true);
            Document query = new Document();
            // query.append("UID", "100030825642136");
            // query.append("Admins", 9999);
            // query.append("Members", new Document("$gt", 8000));
            // query.append("Members", new Document("$gt", 10000));
            // query.append("Admins", new Document("$ne", 0));

            FindIterable<Document> iterable = collection.find()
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