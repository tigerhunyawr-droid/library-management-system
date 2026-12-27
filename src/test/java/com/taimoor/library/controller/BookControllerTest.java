package com.taimoor.library.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookControllerTest {
    private static final String KEY = "test-api-key";
    @Autowired MockMvc mvc;

    private String bookJson(String isbn) {
        return "{\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"isbn\":\"" + isbn
                + "\",\"category\":\"Programming\",\"totalCopies\":3}";
    }

    @Test void createBookReturns201() throws Exception {
        mvc.perform(post("/api/v1/books").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(bookJson("978-0134685991")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.availableCopies").value(3))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test void missingApiKeyIs401() throws Exception {
        mvc.perform(get("/api/v1/books")).andExpect(status().isUnauthorized());
    }

    @Test void wrongApiKeyIs401() throws Exception {
        mvc.perform(get("/api/v1/books").header("X-API-Key", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test void invalidBookIs400() throws Exception {
        mvc.perform(post("/api/v1/books").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"author\":\"\",\"totalCopies\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test void duplicateIsbnIs409() throws Exception {
        mvc.perform(post("/api/v1/books").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(bookJson("dup-1")))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/books").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(bookJson("dup-1")))
                .andExpect(status().isConflict());
    }

    @Test void unknownBookIs404() throws Exception {
        mvc.perform(get("/api/v1/books/9999").header("X-API-Key", KEY))
                .andExpect(status().isNotFound());
    }

    @Test void searchFindsByAuthor() throws Exception {
        mvc.perform(post("/api/v1/books").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(bookJson("search-1")))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/books?q=bloch").header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/v1/books?q=nonexistent").header("X-API-Key", KEY))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test void deleteBookWorksWhenNothingOnLoan() throws Exception {
        String body = mvc.perform(post("/api/v1/books").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(bookJson("del-1")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(body.split("\"id\":")[1].split(",")[0]);
        mvc.perform(delete("/api/v1/books/" + id).header("X-API-Key", KEY))
                .andExpect(status().isNoContent());
    }
}
