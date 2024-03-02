package controllers;

import java.io.*;

public class concatUID {
    public static void main(String[] args) {
        String outputFilePath = "./out.txt";

        try (PrintWriter outputFileWriter = new PrintWriter(outputFilePath)) {
            for (int i = 0; i <= 2000; i++) {
                String inputFilePath = "D:\\TEMPPPPPPPPPPPPPPPPPPPPP\\" + i + ".txt";
                try (BufferedReader inputFileReader = new BufferedReader(new FileReader(inputFilePath))) {
                    String line;
                    while ((line = inputFileReader.readLine()) != null) {
                        outputFileWriter.println(line);
                    }
                } catch (FileNotFoundException e) {
                    System.out.println("File " + inputFilePath + " không tồn tại. Bỏ qua.");
                }
            }
            outputFileWriter.close();
            System.out.println("Nối tất cả các file thành công. Kết quả được lưu trong " + outputFilePath);
        } catch (IOException e) {
            System.out.println("Đã xảy ra lỗi khi ghi vào file đầu ra.");
            e.printStackTrace();
        }
    }
}