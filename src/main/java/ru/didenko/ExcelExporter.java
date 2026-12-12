package ru.didenko;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class ExcelExporter {

    public static void export(List<Expense> list, String path) throws IOException {
        Workbook book = new XSSFWorkbook(); //naovje
        Sheet sheet = book.createSheet("Траты"); 

        // заголовчики
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Дата");
        header.createCell(1).setCellValue("Категория");
        header.createCell(2).setCellValue("Название");
        header.createCell(3).setCellValue("Сумма");

        //тратыыыыыыыы
        int rowNumber = 1;
        double total = 0;
        for (Expense e : list) {
            Row row = sheet.createRow(rowNumber);
            row.createCell(0).setCellValue(e.getDate().toString());
            row.createCell(1).setCellValue(e.getCategory().getImya());
            row.createCell(2).setCellValue(e.getName());
            row.createCell(3).setCellValue(e.getAmount());
            total += e.getAmount();
            rowNumber++;
        }

        // итогошечки
        Row totalRow = sheet.createRow(rowNumber);
        totalRow.createCell(2).setCellValue("Итого");
        totalRow.createCell(3).setCellValue(total);

        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }

        FileOutputStream out = new FileOutputStream(path);
        book.write(out);
        out.close();
        book.close();
    }
}