package controllers;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShuffleLines {

    public static void main(String[] args) {
        // NameGroups.txt
        // DataUnique.txt
        // Đường dẫn đến file gốc và file mới sau khi xáo trộn
        String outputFile = "DataUnique.txt";
        String inputFile = "NameGroups.txt";

        // Đọc dữ liệu từ file gốc và lưu vào danh sách
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Xáo trộn vị trí của các dòng
        Collections.shuffle(lines);

        // Ghi dữ liệu đã xáo trộn vào file mới
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println("Đã xáo trộn và ghi vào file mới thành công.");
    }
}
