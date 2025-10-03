package controllers;

import com.mongodb.BasicDBObject;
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
import java.util.regex.Pattern;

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
            // BasicDBObject query = new BasicDBObject();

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
            // Japan
            // Inia
            // UK
            // Adrabia Saudi
            // Poland
            // Tanzania
            // Korea
            // Malaysia
            // Congo
            // query.append("Location", "Thailand");
            // query.append("Admins", 9999);
            query.append("Members", new Document("$gt", 50000));
            // query.append("Admins", new Document("$ne", 0));
            query.append("Admins", new Document("$eq", 0));

            // Lấy ra theo language
            // String thaiRegex = "[\u0E00-\u0E7F]";
            // query.append("Name", new BasicDBObject("$regex", thaiRegex));
            // Lấy ra theo language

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

    public static boolean isThaiLanguage(String paragraphs) {
        Pattern thaiPattern = Pattern.compile("[\\u0E00-\\u0E7F]+");
        if (thaiPattern.matcher(paragraphs).find()) {
            return true;
        }
        return false;
    }

}