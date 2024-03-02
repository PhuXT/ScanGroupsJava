package controllers;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class test {

    public static void main(String[] args) {
        String outputFilePath = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroupsAll.txt";
        String inputFilePath = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUnique.txt";

        filterUniqueLines(inputFilePath, outputFilePath);
    }

    private static void filterUniqueLines(String inputFilePath, String outputFilePath) {
        int bufferSize = 8192; // 8 KB buffer size
        int chunkSize = 100000; // Number of lines to process in each chunk
        Set<String> uniqueLines = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(inputFilePath), StandardCharsets.UTF_8), bufferSize)) {
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null) {
                uniqueLines.add(line);

                count++;
                if (count % chunkSize == 0) {
                    processChunk(uniqueLines, outputFilePath);
                    uniqueLines.clear();
                }
            }

            // Process the remaining lines
            processChunk(uniqueLines, outputFilePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void processChunk(Set<String> uniqueLines, String outputFilePath) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(outputFilePath, true), StandardCharsets.UTF_8))) {
            for (String uniqueLine : uniqueLines) {
                writer.write(uniqueLine);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
