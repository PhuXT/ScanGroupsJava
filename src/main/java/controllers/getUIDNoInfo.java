package controllers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

public class getUIDNoInfo {
    public static void main(String[] args) {
        String outPutFile = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDNoInfos.txt";
        String pathInfor1 = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroupsAll.txt";
        String pathInfor2 = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroupsViet.txt";
        String pathInfor3 = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroupsViet2.txt";

        String pathUID1 = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDAll.txt";
        String pathUID2 = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDAll2.txt";
        String pathUID3 = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDAll3.txt";

        getUIDNoInfo(pathInfor1, pathInfor2, pathInfor3, pathUID1, pathUID2, pathUID3, outPutFile);
    }

    public static void getUIDNoInfo(String file1, String file2, String file3, String file4, String file5, String file6,
            String outputFile) {
        try {
            Set<String> result = new HashSet<>();

            processFileParts(file1, file4, result);
            processFileParts(file2, file5, result);
            processFileParts(file3, file6, result);

            writeSetToFile(result, outputFile);

            System.out.println(
                    "IDs in data1, data2, data3 but not in user1, user2, user3 have been saved to " + outputFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void processFileParts(String dataFile, String userFile, Set<String> result) throws IOException {
        int chunkSize = 2000000; // Điều chỉnh kích thước chunk theo mong muốn

        try (BufferedReader dataReader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            Set<String> dataChunk = new HashSet<>();

            while ((line = dataReader.readLine()) != null) {
                dataChunk.add(line.trim());

                if (dataChunk.size() >= chunkSize) {
                    processUserFile(userFile, result, dataChunk);
                    dataChunk.clear();
                }
            }

            // Xử lý phần còn lại (nếu có)
            processUserFile(userFile, result, dataChunk);
        }
    }

    private static void processUserFile(String userFile, Set<String> result, Set<String> dataChunk) throws IOException {
        try (BufferedReader userReader = new BufferedReader(new FileReader(userFile))) {
            String line;

            while ((line = userReader.readLine()) != null) {
                String[] parts = line.split("\\|");

                if (parts.length > 0 && dataChunk.contains(parts[0].trim())) {
                    result.add(parts[0].trim());
                }

            }
        }
    }

    private static void writeSetToFile(Set<String> set, String outputFile) throws IOException {
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(Paths.get(outputFile)))) {
            set.forEach(writer::println);
        }
    }
}
