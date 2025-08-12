package im.aefryyu.money_management.service;

import im.aefryyu.money_management.dto.ExpenseDTO;
import im.aefryyu.money_management.entity.ProfileEntity;
import im.aefryyu.money_management.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final ProfileRepository profileRepository;
    private final EmailService  emailService;
    private final ExpenseService expenseService;

    @Value("${money.manager.frontend.url}")
    private String frontendUrl;

    @Scheduled(cron = "0 0 22 * * *", zone = "Asia/Jakarta")
    public void sendDailyIncomeExpenseReminder(){
        log.info("job started: sendDailyIncomeExpenseReminder()");
        List<ProfileEntity> profiles = profileRepository.findAll();
        for(ProfileEntity profile : profiles){
            String body = "Hi " + profile.getName() + ",<br><br>" + "This is a friendly reminder to add your income and expense for today to Money Management. <br><br>" + "<a href=" + frontendUrl + " style='display:inline-block;padding:10px 20px;background-color:#4CAF50;color:#fff; text-decoration:none;border-radius:5px;font-weight:bold'>to money management</a>" + "<br><br>Best ho,<br>Money Management team";
            emailService.sendEmail(profile.getEmail(), "Daily reminder: add to your income or expense", body);
        }
    }

    @Scheduled(cron = "0 0 23 * * *", zone = "Asia/Jakarta")
    public void sendDailyExpenseSummary(){
        log.info("job started: sendDailyExpenseSummary()");
        List<ProfileEntity> profiles = profileRepository.findAll();
        for(ProfileEntity profile : profiles){
            List<ExpenseDTO> todayExpense = expenseService.getExpensesForUserAndDate(profile.getId(), LocalDate.now());
            if(!todayExpense.isEmpty()){
                StringBuilder table = new StringBuilder();
                table.append("<table style='border-collapse:collapse; width:100%;'>");
                table.append("<tr style='background-color:#4CAF50;'><th style='border:1px; solid #ddd; padding:8px;'>S.no</th><th style='border:1px; solid #ddd; padding:8px'>Name</th><th style='border:1px; solid #ddd; padding:8px'>Amount</th><th style='border:1px; solid #ddd; padding:8px'>Category</th></tr>");
                int i = 1;
                for(ExpenseDTO expense : todayExpense){
                    table.append("<tr>");
                    table.append("<td style='border:1px; solid #ddd; padding:8px'>").append(i++).append("</td>");
                    table.append("<td style='border:1px; solid #ddd; padding:8px'>").append(expense.getName()).append("</td>");
                    table.append("<td style='border:1px; solid #ddd; padding:8px'>").append(expense.getAmount()).append("</td>");
                    table.append("<td style='border:1px; solid #ddd; padding:8px'>").append(expense.getCategoryId() != null ? expense.getCategoryId() : "N/A").append("</td>");
                    table.append("</tr>");
                }
                table.append("</table>");
                String body = "Hi, " + profile.getName() + ",<br/><br/> here is a summary of your expenses for today:<br/><br/> "+table+"<br/><br/>best fuck you<br/>money management";
                emailService.sendEmail(profile.getEmail(), "your daily expenses summary", body);
            }
        }
    }
}
