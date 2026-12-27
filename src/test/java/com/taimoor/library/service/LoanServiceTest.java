package com.taimoor.library.service;

import com.taimoor.library.dto.IssueRequest;
import com.taimoor.library.model.Book;
import com.taimoor.library.model.Loan;
import com.taimoor.library.model.Member;
import com.taimoor.library.repository.BookRepository;
import com.taimoor.library.repository.LoanRepository;
import com.taimoor.library.repository.MemberRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class LoanServiceTest {
    @Autowired LoanService loans;
    @Autowired BookRepository books;
    @Autowired MemberRepository members;
    @Autowired LoanRepository loanRepository;

    private Book book(int copies) {
        return books.save(new Book("Clean Code", "Robert C. Martin", "978-0132350884", "Programming", copies));
    }

    private Member member() {
        return members.save(new Member("Taimoor", "taimoor@example.com", "03001234567"));
    }

    @Test void issueDecrementsAvailableCopiesAndSetsDueDate() {
        Book b = book(2);
        Member m = member();
        Loan loan = loans.issue(new IssueRequest(b.getId(), m.getId()));
        assertEquals(Loan.Status.ACTIVE, loan.getStatus());
        assertEquals(LocalDate.now(), loan.getIssueDate());
        assertEquals(LocalDate.now().plusDays(14), loan.getDueDate());
        assertEquals(1, books.findById(b.getId()).orElseThrow().getAvailableCopies());
    }

    @Test void issueFailsWhenNoCopiesAvailable() {
        Book b = book(1);
        Member m = member();
        loans.issue(new IssueRequest(b.getId(), m.getId()));
        Member m2 = members.save(new Member("Anas", "anas@example.com", null));
        assertThrows(LibraryException.class, () -> loans.issue(new IssueRequest(b.getId(), m2.getId())));
    }

    @Test void issueFailsForSuspendedMember() {
        Book b = book(1);
        Member m = member();
        m.setStatus(Member.Status.SUSPENDED);
        members.save(m);
        assertThrows(LibraryException.class, () -> loans.issue(new IssueRequest(b.getId(), m.getId())));
    }

    @Test void issueFailsForUnknownBookOrMember() {
        Member m = member();
        assertThrows(ResourceNotFoundException.class, () -> loans.issue(new IssueRequest(999L, m.getId())));
        Book b = book(1);
        assertThrows(ResourceNotFoundException.class, () -> loans.issue(new IssueRequest(b.getId(), 999L)));
    }

    @Test void memberCannotExceedFiveActiveLoans() {
        Member m = member();
        for (int i = 0; i < 5; i++) {
            Book b = books.save(new Book("Book " + i, "Author", "isbn-" + i, "General", 1));
            loans.issue(new IssueRequest(b.getId(), m.getId()));
        }
        Book sixth = books.save(new Book("Book 5", "Author", "isbn-5", "General", 1));
        assertThrows(LibraryException.class, () -> loans.issue(new IssueRequest(sixth.getId(), m.getId())));
    }

    @Test void returnOnTimeHasZeroFineAndRestoresCopy() {
        Book b = book(1);
        Member m = member();
        Loan loan = loans.issue(new IssueRequest(b.getId(), m.getId()));
        Loan returned = loans.returnBook(loan.getId());
        assertEquals(Loan.Status.RETURNED, returned.getStatus());
        assertEquals(0, returned.getFineAmount());
        assertEquals(1, books.findById(b.getId()).orElseThrow().getAvailableCopies());
    }

    @Test void returnLateChargesTenPerDay() {
        Book b = book(1);
        Member m = member();
        Loan loan = loans.issue(new IssueRequest(b.getId(), m.getId()));
        Loan stored = loanRepository.findById(loan.getId()).orElseThrow();
        // Simulate a loan issued 19 days ago (due 5 days ago) via a direct save.
        Loan overdue = new Loan(b, m, LocalDate.now().minusDays(19), LocalDate.now().minusDays(5));
        loanRepository.delete(stored);
        loanRepository.save(overdue);
        b.setAvailableCopies(0);
        books.save(b);
        Loan returned = loans.returnBook(overdue.getId());
        assertEquals(50, returned.getFineAmount());
        assertEquals(1, books.findById(b.getId()).orElseThrow().getAvailableCopies());
    }

    @Test void doubleReturnIsRejected() {
        Book b = book(1);
        Member m = member();
        Loan loan = loans.issue(new IssueRequest(b.getId(), m.getId()));
        loans.returnBook(loan.getId());
        assertThrows(LibraryException.class, () -> loans.returnBook(loan.getId()));
    }

    @Test void overdueListFindsOnlyOverdueActiveLoans() {
        Book b = book(2);
        Member m = member();
        Loan active = loans.issue(new IssueRequest(b.getId(), m.getId()));
        assertTrue(loans.overdue().isEmpty());
        Loan stored = loanRepository.findById(active.getId()).orElseThrow();
        Loan overdue = new Loan(b, m, LocalDate.now().minusDays(20), LocalDate.now().minusDays(6));
        loanRepository.delete(stored);
        loanRepository.save(overdue);
        assertEquals(1, loans.overdue().size());
    }
}
