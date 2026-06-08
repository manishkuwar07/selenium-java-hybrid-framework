package Utilities;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.*;

public class excelReader {

    private FileInputStream fi;
    private FileOutputStream fo;
    private XSSFWorkbook workbook;
    private String path;

    public excelReader(String path) throws IOException {
        this.path = path;
        fi = new FileInputStream(path);
        workbook = new XSSFWorkbook(fi);
    }

    public int getRowCount(String sheetName) {
        XSSFSheet sheet = workbook.getSheet(sheetName);
        return sheet.getLastRowNum();
    }

    public int getCellCount(String sheetName, int rowNum) {
        XSSFSheet sheet = workbook.getSheet(sheetName);
        XSSFRow row = sheet.getRow(rowNum);
        return row.getLastCellNum();
    }

    public String getCellData(String sheetName, int rowNum, int colNum) {

        XSSFSheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) return "";

        XSSFRow row = sheet.getRow(rowNum);
        if (row == null) return "";

        XSSFCell cell = row.getCell(colNum);
        if (cell == null) return "";

        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell);
    }

    public void setCellData(String sheetName, int rowNum, int colNum, String data) throws IOException {

        XSSFSheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            sheet = workbook.createSheet(sheetName);
        }

        XSSFRow row = sheet.getRow(rowNum);
        if (row == null) {
            row = sheet.createRow(rowNum);
        }

        XSSFCell cell = row.createCell(colNum);
        cell.setCellValue(data);

        fo = new FileOutputStream(path);
        workbook.write(fo);
        fo.close();
    }

    public void fillGreenColor(String sheetName, int rowNum, int colNum) throws IOException {

        XSSFSheet sheet = workbook.getSheet(sheetName);
        XSSFRow row = sheet.getRow(rowNum);
        XSSFCell cell = row.getCell(colNum);

        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREEN.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        cell.setCellStyle(style);

        fo = new FileOutputStream(path);
        workbook.write(fo);
        fo.close();
    }

    public void fillRedColor(String sheetName, int rowNum, int colNum) throws IOException {

        XSSFSheet sheet = workbook.getSheet(sheetName);
        XSSFRow row = sheet.getRow(rowNum);
        XSSFCell cell = row.getCell(colNum);

        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.RED.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        cell.setCellStyle(style);

        fo = new FileOutputStream(path);
        workbook.write(fo);
        fo.close();
    }

    public void closeWorkbook() throws IOException {
        workbook.close();
        fi.close();
    }
}
