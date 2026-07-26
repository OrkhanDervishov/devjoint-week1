package com.example.library.repository;

import com.example.library.entity.Author;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    /** Single query with a join fetch - avoids the N+1 on the detail endpoint. */
    @EntityGraph(attributePaths = "books")
    Optional<Author> findWithBooksById(Long id);

    Page<Author> findByLastNameContainingIgnoreCase(String lastName, Pageable pageable);

    boolean existsByFirstNameIgnoreCaseAndLastNameIgnoreCase(String firstName, String lastName);
}
