package com.taimoor.library.repository;

import com.taimoor.library.model.Loan;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    @EntityGraph(attributePaths = {"book", "member"})
    @Override
    Optional<Loan> findById(Long id);

    long countByMemberIdAndStatus(Long memberId, Loan.Status status);

    @EntityGraph(attributePaths = {"book", "member"})
    Page<Loan> findByMemberId(Long memberId, Pageable pageable);

    @EntityGraph(attributePaths = {"book", "member"})
    Page<Loan> findByStatus(Loan.Status status, Pageable pageable);

    @Query("SELECT l FROM Loan l JOIN FETCH l.book JOIN FETCH l.member"
            + " WHERE l.status = 'ACTIVE' AND l.dueDate < :today")
    List<Loan> findOverdue(@Param("today") LocalDate today);

    @Query("SELECT l FROM Loan l JOIN FETCH l.book JOIN FETCH l.member"
            + " WHERE l.status = 'ACTIVE' AND l.dueDate BETWEEN :today AND :until")
    List<Loan> findDueBetween(@Param("today") LocalDate today, @Param("until") LocalDate until);

    @Query("SELECT COALESCE(SUM(l.fineAmount), 0) FROM Loan l WHERE l.status = 'RETURNED'")
    long totalFinesCollected();
}
