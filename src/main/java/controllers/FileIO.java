package controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class FileIO {
	private String filePath;
	private String lineConten;
	
	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}
	public void setLineConten(String lineConten) {
		this.lineConten = lineConten;
	}
	
	public static ArrayList<String> ConverFileToList(String Path){
        Path pathFile = Paths.get(Path);
        ArrayList<String> list = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(pathFile)) {
			String line;
			while ((line = reader.readLine()) != null) {
				list.add(line);
			}
            return list;
		} catch (IOException e) {
			e.printStackTrace();
		}
        return list;
    }
}
