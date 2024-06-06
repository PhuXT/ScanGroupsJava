package controllers;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class ImportInforToMongoDB {
    @SuppressWarnings("finally")
    public static void main(String[] args) {
        try {
            // Kết nối đến cơ sở dữ liệu MongoDB
            MongoClient mongoClient = MongoClients.create("mongodb://PVP123456:PVP123456@localhost:27017/");
            MongoDatabase database = mongoClient.getDatabase("VanPhuFB");
            MongoCollection<Document> collection = database.getCollection("UIDGroups");

            // Đọc dữ liệu từ file txt
            BufferedReader br = new BufferedReader(
                    // InforGroupsViet
                    // InforGroupsViet2
                    // InforGroupsViet3
                    // InforGroupsUSAll
                    // InforGroupsAll
                    //
                    // InforGroupsAll2
                    // InforGroupGOOD
                    // InforGroupsAllGood
                    // InforGroupsTonghopAll
                    // GeoriaInforAll
                    new InputStreamReader(new FileInputStream("InforGroups.txt"),
                            StandardCharsets.UTF_8));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length != 4) {
                    continue;
                }
                String UID = parts[0];
                String name = parts[1].split(":")[1].trim();
                String members = parts[2].split(":")[1].trim();
                String admins = parts[3].split(":")[1].trim();
                try {

                    Document document = new Document("UID", UID)
                            .append("Name", name)
                            .append("Members", Integer.parseInt(members))
                            .append("Admins", Integer.parseInt(admins))
                            .append("Location", "Tong Hop")
                            .append("PostStatus", "CAN_POST_AFTER_APPROVAL");

                    // Thêm document vào collection
                    collection.insertOne(document);
                } catch (Exception e) {

                    Document filter = new Document("UID", UID);

                    Document document = new Document("UID", UID)
                            .append("Admins", Integer.parseInt(admins))
                            .append("Members", Integer.parseInt(members));
                    Document update = new Document("$set", document);
                    // System.out.println(UID + " update");

                    collection.updateOne(filter, update);
                } finally {
                    continue;
                }

                // Tạo một document để lưu trữ thông tin

            }
            br.close();

            System.out.println("Dữ liệu đã được thêm vào cơ sở dữ liệu MongoDB.");

            // Đóng kết nối MongoDB
            mongoClient.close();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Lỗi khi thêm dữ liệu vào cơ sở dữ liệu: " + e.getMessage());
        }
    }
}