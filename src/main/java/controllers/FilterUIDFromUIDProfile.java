package controllers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class FilterUIDFromUIDProfile {
    public static void main(String[] args) {
        String inputFile = "./DataUID.txt";
        String outputFile = "./DataUnique.txt";
        Set<String> setDataUID = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
                BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            // 1045233339373595|A~J Quotes|1083|CAN_POST_WITHOUT_APPROVALOPEN

            String line;
            while ((line = reader.readLine()) != null) {
                // Split line into id and pass using ":" as a delimiter
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    // System.out.println(parts[2]);
                    int memberCount = 0;
                    try {
                        memberCount = Integer.parseInt(parts[2]);
                    } catch (Exception e) {
                        continue;
                    }
                    if (memberCount > 1000) {
                        setDataUID.add(parts[0].trim());
                        // writer.write(parts[0].trim()); // trim to remove leading/trailing whitespaces
                        // writer.newLine();
                    }
                    // Extract and write the id to the output file

                }
            }
            for (String uid : setDataUID) {
                writer.write(uid); // trim to remove leading/trailing whitespaces
                writer.newLine();
            }

            System.out.println("IDs extracted and written to the output file.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
