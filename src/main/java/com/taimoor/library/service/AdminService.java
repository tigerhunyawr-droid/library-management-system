package com.taimoor.library.service;

import com.taimoor.library.dto.AdminStatsResponse;
import com.taimoor.library.model.Book;
import com.taimoor.library.model.Loan;
import com.taimoor.library.repository.BookRepository;
import com.taimoor.library.repository.LoanRepository;
import com.taimoor.library.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminService {
    private final BookRepository books;
    private final MemberRepository members;
    private final LoanRepository loans;

    public AdminService(BookRepository books, MemberRepository members, LoanRepository loans) {
        this.books = books;
        this.members = members;
        this.loans = loans;
    }

    public AdminStatsResponse stats() {
        long totalBooks = books.count();
        long totalCopies = books.findAll().stream().mapToLong(Book::getTotalCopies).sum();
        long availableCopies = books.findAll().stream().mapToLong(Book::getAvailableCopies).sum();
        return new AdminStatsResponse(
                totalBooks,
                totalCopies,
                availableCopies,
                members.count(),
                countActiveLoans(),
                loans.count(),
                loans.findOverdue(java.time.LocalDate.now()).size(),
                loans.totalFinesCollected());
    }

    private long countActiveLoans() {
        return loans.findByStatus(Loan.Status.ACTIVE,
                org.springframework.data.domain.Pageable.unpaged()).getTotalElements();
    }
}
