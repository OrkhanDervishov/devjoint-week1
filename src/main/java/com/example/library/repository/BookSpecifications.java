package com.example.library.repository;

import com.example.library.entity.Book;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

/**
 * Type-safe optional filters for {@code GET /api/v1/books}. Building the query
 * dynamically keeps the repository free of "WHERE (:param IS NULL OR ...)" HQL.
 */
public final class BookSpecifications {

    private BookSpecifications() {
    }

    /**
     * Join-fetches the author so that listing books stays a single query.
     * The count query (result type Long) must not carry the fetch, otherwise
     * Hibernate rejects it - hence the result-type guard.
     */
    public static Specification<Book> fetchAuthor() {
        return (root, query, cb) -> {
            if (query != null && Long.class != query.getResultType() && long.class != query.getResultType()) {
                root.fetch("author", JoinType.LEFT);
            }
            return null; // no predicate, only a fetch hint
        };
    }

    public static Specification<Book> titleContains(String title) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.<String>get("title")), "%" + title.toLowerCase() + "%");
    }

    public static Specification<Book> genreEquals(String genre) {
        return (root, query, cb) ->
                cb.equal(cb.lower(root.<String>get("genre")), genre.toLowerCase());
    }

    public static Specification<Book> hasAuthor(Long authorId) {
        return (root, query, cb) ->
                cb.equal(root.get("author").get("id"), authorId);
    }

    public static Specification<Book> availableOnly() {
        return (root, query, cb) -> cb.greaterThan(root.<Integer>get("availableCopies"), 0);
    }
}
