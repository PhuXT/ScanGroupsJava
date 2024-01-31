package controllers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class getUIDNoAdminNotChecked {
    public static void main(String[] args) {
        // timUIDNoAdminChuaClaim();
        timUIDChuaCheckInfo();
    }

    private static void timUIDChuaCheckInfo() {
        // String filePath1 =
        // "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDScanInforGroups.txt";
        // String filePath2 =
        // "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups.txt";

        String filePath1 = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDNoAdminAll.txt";
        String filePath2 = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDNoAdminCheckedAll.txt";

        List<String> linesFile1 = readLinesFromFile(filePath1);
        List<String> linesFile2 = readLinesFromFile(filePath2);
        Set<String> lineSetFile2 = new HashSet<>();
        ;
        List<String> uniqueLinesFile1 = new ArrayList<>();
        for (String line : linesFile2) {
            String uid;
            try {
                uid = line.split("\\|")[1].split(": ")[1];
            } catch (Exception e) {
                continue;
            }
            lineSetFile2.add(uid);
        }
        for (String line : linesFile1) {
            if (!lineSetFile2.contains(line)) {
                uniqueLinesFile1.add(line);
            }
        }
        Set<String> data = new HashSet<>(uniqueLinesFile1);
        String outputFile = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDNoAdminNotChecked.txt";
        writeLinesToFile2(outputFile, (HashSet<String>) data);
    }

    private static List<String> readLinesFromFile(String filePath) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lines;
    }

    private static void writeLinesToFile2(String filePath, HashSet<String> lines) {
        try (FileWriter writer = new FileWriter(filePath)) {
            for (String line : lines) {
                writer.write(line + System.lineSeparator());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
