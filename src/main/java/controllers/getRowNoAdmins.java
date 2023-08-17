package controllers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class getRowNoAdmins {
    public static void main(String[] args) throws IOException {
        String input = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups.txt";
        String output = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\LineNoAdmin.txt";

        // _____________________Lấy noAdmin đã check xong________________
        // getRowNoAdminsGraph(input, output);
        // getdongAdminChuaXacDinh(input, output);
        // getUID(input, output);
        splitKeyWords(input, output);

        // BufferedReader reader = new BufferedReader(
        // new
        // FileReader("C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups.txt"));
        // PrintWriter writer = new PrintWriter(
        // new FileWriter("C:\\Users\\Phamp\\eclipse-workspace\\Swing\\LineNoAdmin.txt",
        // true));
        // String line;
        // while ((line = reader.readLine()) != null) {
        // if ((line.indexOf(".") > 0 || line.indexOf(",") > 0) &&
        // line.split("\\|")[2].equals("Admins: 0")) {
        // System.out.println(line);
        // }
        // }
    }

    public static void getRowNoAdminsGraph(String input, String output) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(input));
        PrintWriter pWriter = new PrintWriter(new FileWriter(output));
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.contains("Admins: 0") && line.contains("|Members:")) {
                int members = Integer.parseInt(line.split("\\|")[1].split(":")[1].replace(" ", ""));
                if (members > 5000) {
                    System.out.println(line);
                }
            }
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
        int lineSplit = 6;
        BufferedReader reader = new BufferedReader(new FileReader(input));
        PrintWriter pWriter = new PrintWriter(new FileWriter(output));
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
