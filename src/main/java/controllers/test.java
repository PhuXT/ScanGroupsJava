package controllers;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.json.JSONArray;
import org.json.JSONObject;

public class test {
    public static void main(String[] args) throws IOException {
        String fileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDScanInforGroups.txt";
        ArrayList<String> dataUIDSplit = splitUID(ContainsVariable.count_UIDCheck, fileUID);
        System.out.println(dataUIDSplit);

        ArrayList<String> arlist = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(
                "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroupsAll.txt"));
        String line = null;
        while ((line = reader.readLine()) != null) {
            if (!line.contains("members: undefined")) {
                arlist.add(line);
            }
        }

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(
                                "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUnique.txt", true),
                        StandardCharsets.UTF_8))) {
            for (String UID : dataUIDSplit) {
                writer.println(UID);
                writer.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public static ArrayList<String> splitUID(int lineSplit, String path) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(path));
        String line;
        String currentPartUID = "";
        ArrayList<String> partsUID = new ArrayList<>();
        int lineCount = 0;
        while (true) {
            line = reader.readLine();
            if (line == null) {
                partsUID.add(currentPartUID);
                break;
            }
            currentPartUID += line + "|";
            lineCount++;
            if (lineCount == lineSplit) {
                partsUID.add(currentPartUID);
                currentPartUID = "";
                lineCount = 0;
            }

        }
        reader.close();
        return partsUID;
    }

}
