package com.taimoor.library.service;

import com.taimoor.library.model.Loan;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ReminderService {
    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);
    private final LoanService loans;

    public ReminderService(LoanService loans) { this.loans = loans; }

    /** One reminder line per loan that is due soon or already overdue. */
    public List<String> buildReminders() {
        LocalDate today = LocalDate.now();
        List<String> lines = new java.util.ArrayList<>();
        for (Loan loan : loans.dueSoon()) {
            long days = ChronoUnit.DAYS.between(today, loan.getDueDate());
            lines.add("REMINDER: '" + loan.getBook().getTitle() + "' borrowed by "
                    + loan.getMember().getName() + " (" + loan.getMember().getEmail() + ") is due in "
                    + days + " day(s), on " + loan.getDueDate() + ".");
        }
        for (Loan loan : loans.overdue()) {
            long days = ChronoUnit.DAYS.between(loan.getDueDate(), today);
            lines.add("OVERDUE: '" + loan.getBook().getTitle() + "' borrowed by "
                    + loan.getMember().getName() + " (" + loan.getMember().getEmail() + ") is "
                    + days + " day(s) overdue since " + loan.getDueDate() + ".");
        }
        return lines;
    }

    /** Runs every morning at 08:00; in production this is where reminder emails would be sent. */
    @Scheduled(cron = "0 0 8 * * *")
    public void dailyReminderCheck() {
        List<String> reminders = buildReminders();
        if (reminders.isEmpty()) {
            log.info("Daily reminder check: nothing due or overdue.");
        } else {
            reminders.forEach(line -> log.info("Daily reminder check: {}", line));
        }
    }
}
