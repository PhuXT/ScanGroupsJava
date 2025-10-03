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

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class getDataFromDB_LayDataFromUIDChiDinh {
    @SuppressWarnings("resource")

    public static void main(String[] args) {
        try {
            MongoClient mongoClient = MongoClients.create("mongodb://PVP123456:PVP123456@localhost:27017/");
            MongoDatabase database = mongoClient.getDatabase("AccountAdmin");
            MongoCollection<org.bson.Document> collection = database.getCollection("Admin");
            FileWriter fileWriter = null;
            fileWriter = new FileWriter("./DataUnique.txt", true);
            Document query = new Document("UID", "61557427043118");
            Document result = collection.find(query).first();
            if (result != null) {
                // Lấy trường "group" (dạng mảng)
                List<?> groupArray = result.getList("MyGroups", Object.class);
                System.out.println("Trường group của ID " + ": " + groupArray);
            } else {
                System.out.println("Không tìm thấy tài liệu với ID: ");
            }

            // ---------------
            String filePath = "./DataUID.txt"; // Đường dẫn tới file .txt
            String[] dataArray = null;
            try {
                dataArray = readFileToArray(filePath);

                // Hiển thị dữ liệu đã đọc
                System.out.println("Dữ liệu trong mảng:");
                for (String line : dataArray) {
                    query = new Document("UID", line);
                    result = collection.find(query).first();
                    if (result != null) {
                        // Lấy trường "group" (dạng mảng)
                        List<?> groupArray = result.getList("MyGroups", Object.class);
                        System.out.println("Trường group của ID " + ": " + groupArray);
                        for (Object item : groupArray) {
                            fileWriter.write(String.valueOf(item)); // Chuyển phần tử thành chuỗi và ghi vào file
                            fileWriter.write(System.lineSeparator());
                        }

                    } else {
                        System.out.println("Không tìm thấy tài liệu với ID: ");
                    }

                }
            } catch (IOException e) {
                System.err.println("Đã xảy ra lỗi: " + e.getMessage());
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

    private static String[] readFileToArray(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }

        // Chuyển danh sách sang mảng
        return lines.toArray(new String[0]);
    }

}
