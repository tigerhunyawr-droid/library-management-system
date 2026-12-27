package com.taimoor.library.dto;

import com.taimoor.library.model.Loan;
import java.time.LocalDate;

public record LoanResponse(Long id, Long bookId, String bookTitle, Long memberId, String memberName,
                           LocalDate issueDate, LocalDate dueDate, LocalDate returnDate,
                           int fineAmount, String status, boolean overdue) {
    public static LoanResponse from(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getBook().getId(), loan.getBook().getTitle(),
                loan.getMember().getId(), loan.getMember().getName(), loan.getIssueDate(),
                loan.getDueDate(), loan.getReturnDate(), loan.getFineAmount(),
                loan.getStatus().name(), loan.isOverdue(LocalDate.now()));
    }
}
