package controllers;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class test {
    public static void main(String[] args) {
        String a = "tề";
        byte[] ut = a.getBytes(StandardCharsets.UTF_8);
        String test = new String(ut, StandardCharsets.UTF_8);
        String charset = "UTF-8"; // Mã hóa

        // In ra chuỗi và mã hóa
        System.out.printf("AAAAAAAAA" + test);
        // String fileUIDAll =
        // "./DataUIDAll.txt";
        String outputFilePath = "./DataUIDNoInfos.txt";

        // String fileInforAll =
        // "./InforGroupsAll.txt";

        // InforGroupsViet
        // DataUIDAllViet
        // DataUIDScanInforGroups

        // DataUIDScanInforGroups2
        // InforGroups2

        //
        // UIDUSER
        // UIDUSERCHECKALL
        // DataUIDPofileVietAll
        // InforGroupsViet

        // DataUIDPofileUSAll
        // InforGroupsUSAll

        // DataUIDScanInforGroups3
        // InforGroups3OnlyAdmin
        String fileUIDAll = "./MyGroups.txt";
        String fileInforAll = "./GroupsCheckedAdmins.txt";

        try {
            Set<String> linesInB = readLinesFromInfoAll(fileInforAll);

            try (BufferedReader readerA = new BufferedReader(new FileReader(fileUIDAll));
                    BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {

                String line;
                int lineCount = 0;
                while ((line = readerA.readLine()) != null) {
                    String uid = "";
                    try {
                        uid = line.split("\\|")[1].split(" ")[1].trim();
                    } catch (Exception e) {
                        writer.write(line);
                        writer.newLine();
                        continue;
                    }
                    if (!linesInB.contains(uid)) {
                        writer.write(line);
                        writer.newLine();
                    }

                    // Flush the buffer after a certain number of lines to avoid memory issues
                    lineCount++;
                    if (lineCount % 1000 == 0) {
                        writer.flush();
                    }
                }
                // Flush the buffer for the remaining lines
                writer.flush();
            }

            System.out.println("Comparison completed. Results saved to " + outputFilePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Set<String> readLines(String filePath) throws IOException {
        Set<String> lines = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    private static Set<String> readLinesFromInfoAll(String filePath) throws IOException {
        Set<String> lines = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line.split("\\|")[1].split(" ")[1].trim());
            }
        }
        return lines;
    }
}
