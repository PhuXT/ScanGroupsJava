package controllers;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class ExcelReader {
    public static void main(String[] args) {
        String excelFilePath = "D:\\TEMPPPPPPPPPPPPPPPPPPPPP\\1.xls";
        String outputFilePath = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataNoAdmin.txt";

        try (FileInputStream fis = new FileInputStream(excelFilePath);
                HSSFWorkbook workbook = new HSSFWorkbook(fis);
                PrintWriter writer = new PrintWriter(new FileWriter(outputFilePath))) {

            Sheet sheet = workbook.getSheetAt(0); // Lấy sheet đầu tiên

            for (Row row : sheet) {
                Cell mCell = row.getCell(12); // Cột M (số 12)
                Cell dCell = row.getCell(3); // Cột D (số 3)

                if (mCell != null &&
                        mCell.getNumericCellValue() == 0 &&
                        dCell != null &&
                        dCell.getNumericCellValue() == 0) {

                    Cell aCell = row.getCell(0); // Cột A (số 0)
                    if (aCell != null) {
                        String aValue = aCell.getStringCellValue();
                        writer.println(aValue);
                    }
                }
            }

            System.out.println("Data has been written to " + outputFilePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}1. 100081313234577

Nguyệt Ánh-0 0 0/0 Checkpoint 282-
vô hiệu
hóa	
z