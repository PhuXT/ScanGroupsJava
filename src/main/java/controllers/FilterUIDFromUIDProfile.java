package controllers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class FilterUIDFromUIDProfile {
    public static void main(String[] args) {
        String inputFile = "./DataUID.txt";
        String outputFile = "./DataUnique.txt";
        Set<String> setDataUID = new HashSet<>();

        // -----------Lọc name
        try (FileInputStream fis = new FileInputStream(inputFile);
                InputStreamReader isr = new InputStreamReader(fis, "UTF-8");
                BufferedReader reader = new BufferedReader(isr);
                PrintWriter writer = new PrintWriter(
                        new OutputStreamWriter(new FileOutputStream(outputFile, true), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    // writer.println(line.split("\\|")[1]);
                    setDataUID.add(line.split("\\|")[0]);

                } catch (Exception e) {
                    continue;
                }

            }
            for (String name : setDataUID) {
                writer.println(name);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        // -------------------Lọc UID------------
        // try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
        // BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile, true)))
        // {
        // PrintWriter writer2 = new PrintWriter(
        // new OutputStreamWriter(
        // new FileOutputStream(
        // "./DataUnique.txt", true),
        // StandardCharsets.UTF_8));
        // // 1045233339373595|A~J Quotes|1083|CAN_POST_WITHOUT_APPROVALOPEN

        // String line;
        // while ((line = reader.readLine()) != null) {
        // // Split line into id and pass using ":" as a delimiter
        // String[] parts = line.split("\\|");
        // if (parts.length >= 3) {
        // // System.out.println(parts[2]);
        // int memberCount = 0;

        // String isApprove = "";
        // String nameGroups = "";
        // try {
        // memberCount = Integer.parseInt(parts[2]);
        // isApprove = parts[3];
        // nameGroups = parts[1];

        // } catch (Exception e) {
        // continue;
        // }
        // if (memberCount > 1000) {
        // setDataUID.add(parts[0].trim());
        // // writer.write(parts[0].trim()); // trim to remove leading/trailing
        // whitespaces
        // // writer.newLine();
        // }
        // // Extract and write the id to the output file

        // }
        // }
        // for (String uid : setDataUID) {
        // writer.write(uid); // trim to remove leading/trailing whitespaces
        // writer.newLine();
        // }

        // System.out.println("IDs extracted and written to the output file.");

        // } catch (IOException e) {
        // e.printStackTrace();
        // }
    }
}
