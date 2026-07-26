package com.example.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Owning side of the relationship is {@link Book#getAuthor()}.
 * <p>
 * The {@code books} collection is LAZY and is never serialized to JSON directly:
 * every response leaves the service layer as a DTO, which is what prevents the
 * classic bidirectional {@code Author -> Book -> Author} infinite recursion
 * (StackOverflowError) you get when entities are returned from a controller.
 */
@Entity
@Table(name = "authors", indexes = {
        @Index(name = "idx_author_last_name", columnList = "last_name")
})
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 80)
    private String lastName;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "nationality", length = 60)
    private String nationality;

    /** No cascade on purpose: books have their own lifecycle managed by BookService. */
    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY)
    private List<Book> books = new ArrayList<>();

    protected Author() {
        // required by JPA
    }

    public Author(String firstName, String lastName, LocalDate birthDate, String nationality) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.nationality = nationality;
    }

    /** Keeps both sides of the bidirectional association in sync. */
    public void addBook(Book book) {
        books.add(book);
        book.setAuthor(this);
    }

    public void removeBook(Book book) {
        books.remove(book);
        book.setAuthor(null);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public List<Book> getBooks() {
        return books;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Author author)) {
            return false;
        }
        return id != null && id.equals(author.getId());
    }

    @Override
    public int hashCode() {
        // Constant hash code: id is null before persist, so it must not take part.
        return getClass().hashCode();
    }

    /** Never includes the collection - that would re-introduce the recursion problem. */
    @Override
    public String toString() {
        return "Author{id=" + id + ", firstName='" + firstName + "', lastName='" + lastName + "'}";
    }
}
