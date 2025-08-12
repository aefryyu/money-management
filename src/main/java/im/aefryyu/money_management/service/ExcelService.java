package im.aefryyu.money_management.service;

import im.aefryyu.money_management.dto.ExpenseDTO;
import im.aefryyu.money_management.dto.IncomesDTO;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.stream.IntStream;

@Service
public class ExcelService {


    public void writeIncomeToExcel(OutputStream os, List<IncomesDTO> incomes) {

        try(Workbook workbook = new XSSFWorkbook()){
            Sheet sheet = workbook.createSheet("Incomes");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("S.no");
            header.createCell(1).setCellValue("Name");
            header.createCell(2).setCellValue("Icon");
            header.createCell(3).setCellValue("Category");
            header.createCell(4).setCellValue("Amount");
            header.createCell(5).setCellValue("Date");
            IntStream.range(0, incomes.size())
                    .forEach(i -> {
                        IncomesDTO income = incomes.get(i);
                        Row row = sheet.createRow(i+1);
                        row.createCell(0).setCellValue(i+1);
                        row.createCell(1).setCellValue(income.getName() != null ? income.getName() : "N/A");
                        row.createCell(2).setCellValue(income.getIcon() != null ? income.getIcon() : "N/A");
                        row.createCell(3).setCellValue(income.getCategoryId() != null ? income.getCategoryName() : "N/A");
                        row.createCell(4).setCellValue(income.getAmount() != null ? income.getAmount().doubleValue() : 0);
                        row.createCell(5).setCellValue(income.getDate() != null ? income.getDate().toString() : "N/A");
            });
            workbook.write(os);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void writeExpenseToExcel(OutputStream os, List<ExpenseDTO> expenses) {

        try(Workbook workbook = new XSSFWorkbook()){
            Sheet sheet = workbook.createSheet("Expenses");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("S.no");
            header.createCell(1).setCellValue("Name");
            header.createCell(2).setCellValue("Category");
            header.createCell(3).setCellValue("Amount");
            header.createCell(3).setCellValue("Date");
            IntStream.range(0, expenses.size())
                    .forEach(i -> {
                        ExpenseDTO expense = expenses.get(i);
                        Row row = sheet.createRow(i+1);
                        row.createCell(0).setCellValue(i+1);
                        row.createCell(1).setCellValue(expense.getName() != null ? expense.getName() : "N/A");
                        row.createCell(2).setCellValue(expense.getCategoryId() != null ? expense.getCategoryName() : "N/A");
                        row.createCell(3).setCellValue(expense.getAmount() != null ? expense.getAmount().doubleValue() : 0);
                        row.createCell(4).setCellValue(expense.getDate() != null ? expense.getDate().toString() : "N/A");
                    });
            workbook.write(os);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
