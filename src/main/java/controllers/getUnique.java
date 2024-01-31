package controllers;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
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
        // DataUIDNoAdminAll
        // KeyWords
        // GroupsReCheckedAdmins
        // NameGroups
        // DataUIDNoInfos
        // NameVietNam
        // DataUIDNoInfos
        // KeyWordNotFind
        // out
        // DataUIDGood
        String outputFilePath = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUnique.txt";
        String inputFilePath = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDAllViet.txt";

        // Check DataNoAdmin Unique
        // writer = new PrintWriter(new OutputStreamWriter(new
        // FileOutputStream(filePath, true), "UTF-8"));

        try (FileInputStream fis = new FileInputStream(inputFilePath);
                InputStreamReader isr = new InputStreamReader(fis, "UTF-8");
                BufferedReader reader = new BufferedReader(isr);
                PrintWriter writer = new PrintWriter(
                        new OutputStreamWriter(new FileOutputStream(outputFilePath, true), "UTF-8"))) {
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
