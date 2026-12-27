package com.taimoor.library.service;

import com.taimoor.library.config.LibraryProperties;
import com.taimoor.library.dto.IssueRequest;
import com.taimoor.library.model.Book;
import com.taimoor.library.model.Loan;
import com.taimoor.library.model.Member;
import com.taimoor.library.repository.BookRepository;
import com.taimoor.library.repository.LoanRepository;
import com.taimoor.library.repository.MemberRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LoanService {
    private final LoanRepository loans;
    private final BookRepository books;
    private final MemberRepository members;
    private final LibraryProperties properties;
    private final Clock clock;

    @Autowired
    public LoanService(LoanRepository loans, BookRepository books, MemberRepository members,
                       LibraryProperties properties) {
        this(loans, books, members, properties, Clock.systemDefaultZone());
    }

    LoanService(LoanRepository loans, BookRepository books, MemberRepository members,
                LibraryProperties properties, Clock clock) {
        this.loans = loans;
        this.books = books;
        this.members = members;
        this.properties = properties;
        this.clock = clock;
    }

    /** Fine in whole currency units: finePerDay for each day past the due date, never negative. */
    public int calculateFine(LocalDate dueDate, LocalDate returnDate) {
        long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
        if (daysLate <= 0) {
            return 0;
        }
        return Math.toIntExact(daysLate * properties.getFinePerDay());
    }

    public Loan issue(IssueRequest request) {
        Book book = books.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book " + request.bookId() + " not found."));
        Member member = members.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member " + request.memberId() + " not found."));
        if (member.getStatus() != Member.Status.ACTIVE) {
            throw new LibraryException("Member " + member.getId() + " is suspended and cannot borrow books.");
        }
        if (!book.isAvailable()) {
            throw new LibraryException("No copies of '" + book.getTitle() + "' are currently available.");
        }
        long active = loans.countByMemberIdAndStatus(member.getId(), Loan.Status.ACTIVE);
        if (active >= properties.getMaxActiveLoansPerMember()) {
            throw new LibraryException("Member already has the maximum of "
                    + properties.getMaxActiveLoansPerMember() + " active loans.");
        }
        LocalDate today = LocalDate.now(clock);
        Loan loan = new Loan(book, member, today, today.plusDays(properties.getLoanDays()));
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        books.save(book);
        return loans.save(loan);
    }

    public Loan returnBook(long loanId) {
        return returnBook(loanId, LocalDate.now(clock));
    }

    Loan returnBook(long loanId, LocalDate returnDate) {
        Loan loan = loans.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan " + loanId + " not found."));
        if (loan.getStatus() == Loan.Status.RETURNED) {
            throw new LibraryException("Loan " + loanId + " was already returned on " + loan.getReturnDate() + ".");
        }
        loan.setReturnDate(returnDate);
        loan.setFineAmount(calculateFine(loan.getDueDate(), returnDate));
        loan.setStatus(Loan.Status.RETURNED);
        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        books.save(book);
        return loans.save(loan);
    }

    @Transactional(readOnly = true)
    public Loan get(long id) {
        return loans.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan " + id + " not found."));
    }

    @Transactional(readOnly = true)
    public Page<Loan> list(Long memberId, Loan.Status status, Pageable pageable) {
        if (memberId != null) {
            return loans.findByMemberId(memberId, pageable);
        }
        if (status != null) {
            return loans.findByStatus(status, pageable);
        }
        return loans.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Loan> overdue() {
        return loans.findOverdue(LocalDate.now(clock));
    }

    @Transactional(readOnly = true)
    public List<Loan> dueSoon() {
        LocalDate today = LocalDate.now(clock);
        return loans.findDueBetween(today, today.plusDays(properties.getReminderDaysAhead()));
    }

    @Transactional(readOnly = true)
    public long totalFinesCollected() {
        return loans.totalFinesCollected();
    }
}
