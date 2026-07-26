package com.example.library.mapper;

import com.example.library.dto.author.AuthorDetailResponse;
import com.example.library.dto.author.AuthorRequest;
import com.example.library.dto.author.AuthorResponse;
import com.example.library.dto.author.AuthorSummaryResponse;
import com.example.library.dto.book.BookSummaryResponse;
import com.example.library.entity.Author;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Entity <-> DTO translation. Kept as plain Java (no MapStruct/Lombok) so the
 * project builds with nothing but the declared Spring dependencies.
 */
@Component
public class AuthorMapper {

    private final BookMapper bookMapper;

    public AuthorMapper(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    public AuthorResponse toResponse(Author author) {
        return new AuthorResponse(
                author.getId(),
                author.getFirstName(),
                author.getLastName(),
                author.getFullName(),
                author.getBirthDate(),
                author.getNationality()
        );
    }

    /** Must be called inside the service transaction: touches the lazy books list. */
    public AuthorDetailResponse toDetailResponse(Author author) {
        List<BookSummaryResponse> books = author.getBooks().stream()
                .map(bookMapper::toSummary)
                .toList();

        return new AuthorDetailResponse(
                author.getId(),
                author.getFirstName(),
                author.getLastName(),
                author.getFullName(),
                author.getBirthDate(),
                author.getNationality(),
                books
        );
    }

    public AuthorSummaryResponse toSummary(Author author) {
        return new AuthorSummaryResponse(author.getId(), author.getFullName());
    }

    public Author toEntity(AuthorRequest request) {
        return new Author(
                request.firstName().trim(),
                request.lastName().trim(),
                request.birthDate(),
                normalize(request.nationality())
        );
    }

    public void updateEntity(Author author, AuthorRequest request) {
        author.setFirstName(request.firstName().trim());
        author.setLastName(request.lastName().trim());
        author.setBirthDate(request.birthDate());
        author.setNationality(normalize(request.nationality()));
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
