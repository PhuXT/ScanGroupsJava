package controllers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class tempp {
    public static void processFile(String inputFile, String outputFile) {
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
                BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                // Tách dòng theo ký tự "|"
                String[] parts = line.split("\\|");
                // Ghép các phần lại với ký tự ":"
                String newLine = parts[0] + "|" + parts[1] + "|" + parts[2] + "|" + parts[3] + "|" + parts[4] + "|"
                        + parts[5];
                // "|" + parts[7] + "|" + parts[13];
                try {
                    newLine += "|" + parts[6];
                } catch (Exception e) {
                }
                try {
                    newLine += "|" + parts[13];
                } catch (Exception e) {
                }
                // Ghi dòng mới vào file đầu ra
                writer.write(newLine);
                writer.newLine();
            }
            System.out.println("File '" + outputFile + "' đã được tạo thành công.");
        } catch (IOException e) {
            System.err.println("Đã có lỗi xảy ra: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Đường dẫn đến file gốc và file đầu ra
        String inputFile = "./NameGroups.txt"; // Thay thế bằng đường dẫn thực tế của bạn
        String outputFile = "./DataUnique.txt"; // Thay thế bằng đường dẫn thực tế của bạn

        // Gọi hàm để xử lý file
        processFile(inputFile, outputFile);
    }
}