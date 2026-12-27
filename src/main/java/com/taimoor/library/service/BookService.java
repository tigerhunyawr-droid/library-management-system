package com.taimoor.library.service;

import com.taimoor.library.dto.BookRequest;
import com.taimoor.library.model.Book;
import com.taimoor.library.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookService {
    private final BookRepository books;

    public BookService(BookRepository books) { this.books = books; }

    public Book create(BookRequest request) {
        if (request.isbn() != null && !request.isbn().isBlank() && books.existsByIsbn(request.isbn())) {
            throw new LibraryException("A book with ISBN " + request.isbn() + " already exists.");
        }
        if (request.totalCopies() < 1) {
            throw new LibraryException("totalCopies must be at least 1.");
        }
        return books.save(new Book(request.title(), request.author(), request.isbn(),
                request.category(), request.totalCopies()));
    }

    @Transactional(readOnly = true)
    public Book get(long id) {
        return books.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book " + id + " not found."));
    }

    @Transactional(readOnly = true)
    public Page<Book> list(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return books.findAll(pageable);
        }
        return books.search(query.trim(), pageable);
    }

    public Book update(long id, BookRequest request) {
        Book book = get(id);
        int onLoan = book.getTotalCopies() - book.getAvailableCopies();
        if (request.totalCopies() < onLoan) {
            throw new LibraryException("totalCopies cannot be below " + onLoan + " copies currently on loan.");
        }
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setIsbn(request.isbn());
        book.setCategory(request.category());
        book.setAvailableCopies(request.totalCopies() - onLoan);
        book.setTotalCopies(request.totalCopies());
        return books.save(book);
    }

    public void delete(long id) {
        Book book = get(id);
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            throw new LibraryException("Cannot delete a book that has copies on loan.");
        }
        books.delete(book);
    }
}
