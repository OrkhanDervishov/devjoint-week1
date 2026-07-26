package com.example.library.mapper;

import com.example.library.dto.author.AuthorSummaryResponse;
import com.example.library.dto.book.BookRequest;
import com.example.library.dto.book.BookResponse;
import com.example.library.dto.book.BookSummaryResponse;
import com.example.library.entity.Author;
import com.example.library.entity.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public BookResponse toResponse(Book book) {
        Author author = book.getAuthor();
        AuthorSummaryResponse authorSummary = (author == null)
                ? null
                : new AuthorSummaryResponse(author.getId(), author.getFullName());

        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getIsbn(),
                book.getPublicationYear(),
                book.getGenre(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                authorSummary
        );
    }

    public BookSummaryResponse toSummary(Book book) {
        return new BookSummaryResponse(book.getId(), book.getTitle(), book.getIsbn());
    }

    public Book toEntity(BookRequest request, Author author) {
        return new Book(
                request.title().trim(),
                request.isbn().trim(),
                request.publicationYear(),
                normalize(request.genre()),
                request.totalCopies(),
                author
        );
    }

    /**
     * Copies the plain fields only. Copy counts are business state and are
     * recalculated by the service so that borrowed copies stay consistent.
     */
    public void updateEntity(Book book, BookRequest request, Author author) {
        book.setTitle(request.title().trim());
        book.setIsbn(request.isbn().trim());
        book.setPublicationYear(request.publicationYear());
        book.setGenre(normalize(request.genre()));
        book.setAuthor(author);
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
