package controllers;

import java.io.*;
import java.util.HashSet;
import java.util.Set;

public class getUIDNotChecked {
    public static void main(String[] args) {
        // String fileUIDAll =
        // "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDAll.txt";
        String fileUIDAll = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDScanInforGroups.txt";

        // String fileInforAll =
        // "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroupsAll.txt";

        // InforGroupsViet
        // DataUIDAllViet
        // DataUIDScanInforGroups
        String fileInforAll = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups.txt";

        String outputFilePath = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDNoInfos.txt";

        try {
            Set<String> linesInB = readLinesFromInfoAll(fileInforAll);

            try (BufferedReader readerA = new BufferedReader(new FileReader(fileUIDAll));
                    BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {

                String line;
                int lineCount = 0;
                while ((line = readerA.readLine()) != null) {
                    if (!linesInB.contains(line)) {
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
                lines.add(line.split("\\|")[0].trim());
            }
        }
        return lines;
    }
}
