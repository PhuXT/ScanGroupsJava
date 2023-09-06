package controllers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashSet;
import java.util.Set;

public class getUnique {
    public static void main(String[] args) {
        Set<String> uniqueLines = new HashSet<>();
        // Check Line Uiniqe
        // DataUID
        // InforGroupsAll
        // NameGroups
        String outputFilePath = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUnique.txt";
        String inputFilePath = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUID.txt";

        // Check DataNoAdmin Unique
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFilePath));
                PrintWriter writer = new PrintWriter(new FileWriter(outputFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!uniqueLines.contains(line)) {
                    uniqueLines.add(line);
                    writer.println(line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
