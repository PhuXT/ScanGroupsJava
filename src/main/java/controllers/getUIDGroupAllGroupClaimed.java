package controllers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class getUIDGroupAllGroupClaimed {
    public static void main(String[] args) {
        String inputFile = "D:\\Lấy uid\\input.txt"; // file gốc
        String outputFile = "D:\\Lấy uid\\output.txt"; // file kết quả

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile));
                BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile))) {

            String line;
            while ((line = br.readLine()) != null) {
                // Tách theo dấu |
                String[] parts = line.split("\\|");

                // Kiểm tra có đủ phần tử
                if (parts.length > 1) {
                    String result = parts[1].trim(); // lấy phần tử thứ 1 (index 1)
                    bw.write(result);
                    bw.newLine();
                }
            }

            System.out.println("Đã lọc và lưu kết quả vào " + outputFile);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
