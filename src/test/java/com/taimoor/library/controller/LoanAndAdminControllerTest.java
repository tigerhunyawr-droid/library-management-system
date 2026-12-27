package com.taimoor.library.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoanAndAdminControllerTest {
    private static final String KEY = "test-api-key";
    @Autowired MockMvc mvc;

    private long createBook() throws Exception {
        String body = mvc.perform(post("/api/v1/books").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Refactoring\",\"author\":\"Martin Fowler\","
                                + "\"isbn\":\"978-0201485677\",\"category\":\"Programming\",\"totalCopies\":1}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(body.split("\"id\":")[1].split(",")[0]);
    }

    private long createMember(String email) throws Exception {
        String body = mvc.perform(post("/api/v1/members").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Taimoor\",\"email\":\"" + email + "\",\"phone\":\"03001234567\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(body.split("\"id\":")[1].split(",")[0]);
    }

    @Test void fullIssueAndReturnFlow() throws Exception {
        long bookId = createBook();
        long memberId = createMember("taimoor@example.com");
        String loan = mvc.perform(post("/api/v1/loans/issue").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":" + bookId + ",\"memberId\":" + memberId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.fineAmount").value(0))
                .andReturn().getResponse().getContentAsString();
        long loanId = Long.parseLong(loan.split("\"id\":")[1].split(",")[0]);

        mvc.perform(get("/api/v1/books/" + bookId).header("X-API-Key", KEY))
                .andExpect(jsonPath("$.availableCopies").value(0));

        mvc.perform(post("/api/v1/loans/" + loanId + "/return").header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"))
                .andExpect(jsonPath("$.fineAmount").value(0));

        mvc.perform(get("/api/v1/books/" + bookId).header("X-API-Key", KEY))
                .andExpect(jsonPath("$.availableCopies").value(1));
    }

    @Test void issueWhenNoCopiesLeftIs409() throws Exception {
        long bookId = createBook();
        long m1 = createMember("one@example.com");
        long m2 = createMember("two@example.com");
        mvc.perform(post("/api/v1/loans/issue").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":" + bookId + ",\"memberId\":" + m1 + "}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/loans/issue").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":" + bookId + ",\"memberId\":" + m2 + "}"))
                .andExpect(status().isConflict());
    }

    @Test void suspendedMemberCannotBorrow() throws Exception {
        long bookId = createBook();
        long memberId = createMember("suspended@example.com");
        mvc.perform(patch("/api/v1/members/" + memberId + "/status").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SUSPENDED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUSPENDED"));
        mvc.perform(post("/api/v1/loans/issue").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":" + bookId + ",\"memberId\":" + memberId + "}"))
                .andExpect(status().isConflict());
    }

    @Test void duplicateMemberEmailIs409() throws Exception {
        createMember("dup@example.com");
        mvc.perform(post("/api/v1/members").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Other\",\"email\":\"dup@example.com\",\"phone\":null}"))
                .andExpect(status().isConflict());
    }

    @Test void adminStatsAndRemindersWork() throws Exception {
        createBook();
        createMember("stats@example.com");
        mvc.perform(get("/api/v1/admin/stats").header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalBooks").value(1))
                .andExpect(jsonPath("$.totalMembers").value(1))
                .andExpect(jsonPath("$.activeLoans").value(0))
                .andExpect(jsonPath("$.overdueLoans").value(0));
        mvc.perform(get("/api/v1/admin/reminders").header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reminders").isArray());
    }

    @Test void overdueEndpointIsEmptyWhenNothingOverdue() throws Exception {
        mvc.perform(get("/api/v1/loans/overdue").header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
