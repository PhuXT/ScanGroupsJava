// Đang lưu phiên bản 3 cũ claim

package controllers;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FilterLinesFromFiles {
    public static void main(String[] args) {
        String file2Path = "D:\\MyTool\\Swing\\BackupMyGroup.txt"; // Đường dẫn đến file 1
        String file1Path = "D:\\MyTool\\Swing\\DataUID.txt"; // Đường dẫn đến file 2
        String outputFilePath = "D:\\MyTool\\Swing\\NameGroups.txt"; // Đường dẫn đến file kết quả

        try {
            // Đọc tất cả các dòng từ file 1 vào danh sách
            List<String> file1Lines = readLinesFromFile(file1Path);

            // Lọc các dòng trong file 2 chứa bất kỳ dòng nào của file 1
            List<String> matchedLines = filterLinesFromFile(file2Path, file1Lines);

            // Ghi các dòng kết quả vào file
            writeLinesToFile(outputFilePath, matchedLines);

            System.out.println("Đã lọc và ghi các dòng phù hợp vào file: " + outputFilePath);
        } catch (IOException e) {
            System.err.println("Đã xảy ra lỗi: " + e.getMessage());
        }
    }

    // Đọc tất cả các dòng từ một file và trả về danh sách
    private static List<String> readLinesFromFile(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    // Lọc các dòng trong file 2 chứa bất kỳ dòng nào từ file 1
    private static List<String> filterLinesFromFile(String filePath, List<String> patterns) throws IOException {
        List<String> matchedLines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                for (String pattern : patterns) {
                    if (containsManually(line, pattern)) {
                        matchedLines.add(line);
                        break; // Dừng kiểm tra các pattern khác nếu đã tìm thấy
                    }
                }
            }
        }
        return matchedLines;
    }

    // Kiểm tra thủ công xem chuỗi chính có chứa chuỗi con hay không
    private static boolean containsManually(String text, String subText) {
        int textLength = text.length();
        int subTextLength = subText.length();

        for (int i = 0; i <= textLength - subTextLength; i++) {
            int j;
            for (j = 0; j < subTextLength; j++) {
                if (text.charAt(i + j) != subText.charAt(j)) {
                    break;
                }
            }
            if (j == subTextLength) {
                return true; // Tìm thấy chuỗi con
            }
        }
        return false; // Không tìm thấy
    }

    // Ghi danh sách các dòng vào file
    private static void writeLinesToFile(String filePath, List<String> lines) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (String line : lines) {
                writer.println(line);
            }
        }
    }
}
