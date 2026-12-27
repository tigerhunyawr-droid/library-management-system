package com.taimoor.library.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "library")
public class LibraryProperties {
    private String apiKey = "dev-secret-key-change-me";
    private int loanDays = 14;
    private int finePerDay = 10;
    private int maxActiveLoansPerMember = 5;
    private int reminderDaysAhead = 3;

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public int getLoanDays() { return loanDays; }
    public void setLoanDays(int loanDays) { this.loanDays = loanDays; }
    public int getFinePerDay() { return finePerDay; }
    public void setFinePerDay(int finePerDay) { this.finePerDay = finePerDay; }
    public int getMaxActiveLoansPerMember() { return maxActiveLoansPerMember; }
    public void setMaxActiveLoansPerMember(int maxActiveLoansPerMember) { this.maxActiveLoansPerMember = maxActiveLoansPerMember; }
    public int getReminderDaysAhead() { return reminderDaysAhead; }
    public void setReminderDaysAhead(int reminderDaysAhead) { this.reminderDaysAhead = reminderDaysAhead; }
}
