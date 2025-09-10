package com.example.starter.todo.services;

import com.example.starter.todo.model.Todo;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class ExcelGenerator {
    public Workbook generateExcel(Set<Todo> fileName) {
        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Todo Items");

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setBorderBottom(BorderStyle.THIN);

        Font headerFont = workbook.createFont();
        headerFont.setFontHeightInPoints((short) 12);
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.index);

        headerStyle.setFont(headerFont);

        String[] headers = {"Author", "Title", "Content"};

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell headerCell = headerRow.createCell(i);
            headerCell.setCellValue(headers[i]);
            headerCell.setCellStyle(headerStyle);
        }

        int rowNumber = 1;
        for (Todo todo : fileName) {
            Row row = sheet.createRow(rowNumber++);
            row.createCell(0).setCellValue(todo.getAuthor());
            row.createCell(1).setCellValue(todo.getTitle());
            row.createCell(2).setCellValue(todo.getContent());
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        return workbook;

    }
}
