package im.aefryyu.money_management.controller;

import im.aefryyu.money_management.entity.ProfileEntity;
import im.aefryyu.money_management.service.*;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

@RestController
@RequestMapping("/email")
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;
    private final ExcelService excelService;
    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final ProfileService profileService;

    @GetMapping("/income-excel")
    public ResponseEntity<Void> emailIncomeExcel() throws MessagingException {
        ProfileEntity profile = profileService.getCurrentlyProfile();
        String monthName = LocalDate.now()
                .getMonth()
                .getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String fileName = String.format("income_%s.xlsx", monthName);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            excelService.writeIncomeToExcel(outputStream,
                    incomeService.getCurrentMonthIncomeForCurrentUser());

            outputStream.flush();

            emailService.sendEmailWithAttachment(
                    profile.getEmail(),
                    "Your income excel report",
                    "Please find attached your income report",
                    outputStream.toByteArray(),
                    fileName
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate Excel file", e);
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/expense-excel")
    public ResponseEntity<Void> emailExpenseExcel() throws MessagingException {
        ProfileEntity profile = profileService.getCurrentlyProfile();
        String monthName = LocalDate.now()
                .getMonth()
                .getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String fileName = String.format("expense_%s.xlsx", monthName);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            excelService.writeExpenseToExcel(outputStream,
                    expenseService.getCurrentMonthExpenseForCurrentUser());

            outputStream.flush();

            emailService.sendEmailWithAttachment(
                    profile.getEmail(),
                    "Your income excel report",
                    "Please find attached your income report",
                    outputStream.toByteArray(),
                    fileName
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate Excel file", e);
        }
        return ResponseEntity.ok().build();
    }
}
