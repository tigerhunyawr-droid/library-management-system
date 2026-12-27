package com.taimoor.library.dto;

import com.taimoor.library.model.Book;

public record BookResponse(Long id, String title, String author, String isbn, String category,
                           int totalCopies, int availableCopies, boolean available) {
    public static BookResponse from(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(),
                book.getCategory(), book.getTotalCopies(), book.getAvailableCopies(), book.isAvailable());
    }
}
