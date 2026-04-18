package utiles;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ExcelUtil {

    private String filePath;

    public ExcelUtil(String filePath) {
        this.filePath = filePath;
    }

    // Create Excel file if not exists
    public void createExcelFile() throws IOException {
        File file = new File(filePath);

        File parentFolder = file.getParentFile();
        if (parentFolder != null && !parentFolder.exists()) {
            parentFolder.mkdirs();
        }

        if (!file.exists()) {
            Workbook workbook = new XSSFWorkbook();
            FileOutputStream fos = new FileOutputStream(file);
            workbook.write(fos);
            workbook.close();
            fos.close();
        }
    }

    // Write data into Excel sheet
    public void writeData(String sheetName, List<String> data) throws IOException {

        createExcelFile();

        FileInputStream fis = new FileInputStream(filePath);
        Workbook workbook = new XSSFWorkbook(fis);

        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            sheet = workbook.createSheet(sheetName);
        }

        // Clear old data
        int lastRow = sheet.getLastRowNum();
        for (int i = lastRow; i >= 0; i--) {
            Row row = sheet.getRow(i);
            if (row != null) {
                sheet.removeRow(row);
            }
        }

        // Header row
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("StationName");

        // Write data
        for (int i = 0; i < data.size(); i++) {
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(data.get(i));
        }

        fis.close();

        FileOutputStream fos = new FileOutputStream(filePath);
        workbook.write(fos);

        workbook.close();
        fos.close();
    }

    // Read data from Excel sheet
    public List<String> readData(String sheetName) throws IOException {

        List<String> dataList = new ArrayList<>();

        FileInputStream fis = new FileInputStream(filePath);
        Workbook workbook = new XSSFWorkbook(fis);

        Sheet sheet = workbook.getSheet(sheetName);

        if (sheet == null) {
            workbook.close();
            fis.close();
            throw new RuntimeException("Sheet not found: " + sheetName);
        }

        int lastRow = sheet.getLastRowNum();

        // Skip header row
        for (int i = 1; i <= lastRow; i++) {
            Row row = sheet.getRow(i);

            if (row != null) {
                Cell cell = row.getCell(0);

                if (cell != null) {
                    dataList.add(cell.toString().trim());
                }
            }
        }

        workbook.close();
        fis.close();

        return dataList;
    }

    // Compare stations using station code
    public boolean compareStationsByCode(List<String> expected, List<String> actual) {
        return getMissingStationCodes(expected, actual).isEmpty();
    }

    // Get Missing station codes list
    public List<String> getMissingStationCodes(List<String> expected, List<String> actual) {

        List<String> missingCodes = new ArrayList<>();

        // Convert dropdown list to uppercase
        List<String> actualUpper = new ArrayList<>();
        for (String act : actual) {
            actualUpper.add(act.trim().toUpperCase());
        }

        // Compare expected codes
        for (String exp : expected) {

            String expectedCode = exp.trim().toUpperCase();

            if (!actualUpper.contains(expectedCode)) {
                missingCodes.add(expectedCode);
            }
        }

        return missingCodes;
    }

    // Write mismatch station codes into Excel sheet
    public void writeMismatchStations(List<String> missingCodes) throws IOException {
        writeData("MismatchStations", missingCodes);
        System.out.println("MismatchStations sheet updated with missing codes: " + missingCodes);
    }
}