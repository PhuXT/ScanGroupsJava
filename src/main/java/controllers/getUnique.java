package controllers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class getUnique {
	public static void main(String[] args) {
		System.out.println("Hello");
         Set<String> uniqueLines = new HashSet<>();
         try (BufferedReader reader = new BufferedReader(new FileReader("C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUID.txt"));
              BufferedWriter writer = new BufferedWriter(new FileWriter("C:\\Users\\\\Phamp\\eclipse-workspace\\Swing\\Data.txt"))) {
             String line;
             while ((line = reader.readLine()) != null) {
                 if (!uniqueLines.contains(line)) {
                     uniqueLines.add(line);
                     writer.write(line);
                     writer.newLine();
                 }
             }
         } catch (IOException e) {
             e.printStackTrace();
         }
    }
	}

