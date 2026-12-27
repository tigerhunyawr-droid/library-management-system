package com.taimoor.library.controller;

import com.taimoor.library.dto.IssueRequest;
import com.taimoor.library.dto.LoanResponse;
import com.taimoor.library.dto.PageResponse;
import com.taimoor.library.model.Loan;
import com.taimoor.library.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {
    private final LoanService loans;

    public LoanController(LoanService loans) { this.loans = loans; }

    @PostMapping("/issue")
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse issue(@Valid @RequestBody IssueRequest request) {
        return LoanResponse.from(loans.issue(request));
    }

    @PostMapping("/{id}/return")
    public LoanResponse returnBook(@PathVariable long id) {
        return LoanResponse.from(loans.returnBook(id));
    }

    @GetMapping("/{id}")
    public LoanResponse get(@PathVariable long id) {
        return LoanResponse.from(loans.get(id));
    }

    @GetMapping
    public PageResponse<LoanResponse> list(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Loan.Status status,
            @PageableDefault(size = 20) Pageable pageable) {
        return PageResponse.from(loans.list(memberId, status, pageable).map(LoanResponse::from));
    }

    @GetMapping("/overdue")
    public java.util.List<LoanResponse> overdue() {
        return loans.overdue().stream().map(LoanResponse::from).toList();
    }
}
