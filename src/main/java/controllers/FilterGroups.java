package controllers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.List;
import java.nio.file.Files;

public class FilterGroups {
    public static void main(String[] args) throws IOException {

        PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream("C:\\Users\\Phamp\\eclipse-workspace\\Swing\\NameGroups.txt",
                        true),
                "UTF-8"));
        try {
            // Đọc dữ liệu từ file với mã hóa UTF-8
            List<String> lines = Files.readAllLines(
                    Paths.get("C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUID.txt"), StandardCharsets.UTF_8);

            // Hiển thị dữ liệu đọc được
            int i = 0;
            for (String line : lines) {
                System.out.println(i++);
                String[] infosGr = line.split("\\|");
                if (infosGr.length >= 2) {
                    int members = Integer.parseInt(infosGr[1].split(" ")[1].trim());
                    if (members > 10000) {
                        writer.println(infosGr[2]);
                    }
                }
            }
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
