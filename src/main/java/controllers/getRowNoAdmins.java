package controllers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class getRowNoAdmins {
    public static void main(String[] args) throws IOException {
        String input = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups.txt";
        String output = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\LineNoAdmin.txt";

        // getUID(input, output);
        splitKeyWords(input, output);
        // getRowNoAdminsGraph(input, output);

    }

    public static void getRowNoAdminsGraph(String input, String output) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(input));
        PrintWriter pWriter = new PrintWriter(new FileWriter(output));
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.contains("Admins: undefined")) {
                pWriter.println(line);
            }
            // if (line.contains("Admins: 0") && line.contains("|Members:")) {
            // // int members =
            // Integer.parseInt(line.split("\\|")[1].split(":")[1].replace("
            // // ", ""));
            // System.out.println(line);
            // }
        }

        pWriter.close();
        reader.close();
    }

    public static void getUID(String input, String output) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(input));
        PrintWriter pWriter = new PrintWriter(new FileWriter(output));
        String line;
        while ((line = reader.readLine()) != null) {
            pWriter.println(line.split("\\|")[0]);
        }
        pWriter.close();
        reader.close();
    }

    public static void getdongAdminChuaXacDinh(String input, String output) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(input));
        PrintWriter pWriter = new PrintWriter(new FileWriter(output));
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.contains("Admins: undefined") && line.contains("|Members:")) {
                try {
                    int members = Integer.parseInt(line.split("\\|")[1].split(":")[1].replace(" ", ""));
                    if (members > 4000) {
                        pWriter.println(line);
                    }
                } catch (Exception e) {

                }
            }
        }
        pWriter.close();
        reader.close();
    }

    public static void splitKeyWords(String input, String output) throws IOException {
        int lineSplit = 10;
        BufferedReader reader = new BufferedReader(new FileReader(input));
        PrintWriter pWriter = new PrintWriter(new FileWriter(output), true);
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
        for (String k : partsUID) {
            pWriter.println(k);
        }
        reader.close();
        pWriter.close();
    }

}
