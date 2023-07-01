package controllers;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;

public class ExcelReader {
    public static void main(String[] args) {
        String filePath = "path/to/your/excel/file.xlsx";

        try (FileInputStream fis = new FileInputStream(filePath);
                Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0); // Lấy sheet đầu tiên

            for (Row row : sheet) {
                Cell mCell = row.getCell(12); // Cột M (số 12)
                if (mCell != null && mCell.getCellType() == CellType.NUMERIC && mCell.getNumericCellValue() == 0) {
                    Cell aCell = row.getCell(0); // Cột A (số 0)
                    if (aCell != null && aCell.getCellType() == CellType.STRING) {
                        String aValue = aCell.getStringCellValue();
                        System.out.println(aValue);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
