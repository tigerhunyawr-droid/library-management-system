package com.taimoor.library.repository;

import com.taimoor.library.model.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class BookRepositoryTest {
    @Autowired BookRepository books;

    @Test void searchMatchesTitleAuthorIsbnAndCategory() {
        books.save(new Book("Clean Code", "Robert C. Martin", "isbn-a", "Programming", 2));
        books.save(new Book("The Hobbit", "J. R. R. Tolkien", "isbn-b", "Fantasy", 1));
        assertEquals(1, books.search("clean", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, books.search("TOLKIEN", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, books.search("isbn-b", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, books.search("fantasy", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(0, books.search("no-such-book", PageRequest.of(0, 10)).getTotalElements());
    }

    @Test void existsByIsbnDetectsDuplicates() {
        books.save(new Book("Clean Code", "Robert C. Martin", "isbn-a", "Programming", 2));
        assertTrue(books.existsByIsbn("isbn-a"));
    }
}
