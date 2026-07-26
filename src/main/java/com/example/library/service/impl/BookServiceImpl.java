package com.example.library.service.impl;

import com.example.library.dto.book.BookRequest;
import com.example.library.dto.book.BookResponse;
import com.example.library.dto.common.PageResponse;
import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.entity.LoanStatus;
import com.example.library.exception.BusinessRuleException;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.mapper.BookMapper;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.BookSpecifications;
import com.example.library.repository.LoanRepository;
import com.example.library.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final LoanRepository loanRepository;
    private final BookMapper bookMapper;

    public BookServiceImpl(BookRepository bookRepository,
                           AuthorRepository authorRepository,
                           LoanRepository loanRepository,
                           BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.loanRepository = loanRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    public PageResponse<BookResponse> findAll(String title, String genre, Long authorId,
                                              Boolean availableOnly, Pageable pageable) {
        Specification<Book> spec = BookSpecifications.fetchAuthor();

        if (StringUtils.hasText(title)) {
            spec = spec.and(BookSpecifications.titleContains(title.trim()));
        }
        if (StringUtils.hasText(genre)) {
            spec = spec.and(BookSpecifications.genreEquals(genre.trim()));
        }
        if (authorId != null) {
            spec = spec.and(BookSpecifications.hasAuthor(authorId));
        }
        if (Boolean.TRUE.equals(availableOnly)) {
            spec = spec.and(BookSpecifications.availableOnly());
        }

        Page<Book> page = bookRepository.findAll(spec, pageable);
        return PageResponse.from(page.map(bookMapper::toResponse));
    }

    @Override
    public BookResponse findById(Long id) {
        Book book = bookRepository.findWithAuthorById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));

        return bookMapper.toResponse(book);
    }

    @Override
    @Transactional
    public BookResponse create(BookRequest request) {
        String isbn = request.isbn().trim();

        if (bookRepository.existsByIsbn(isbn)) {
            throw new DuplicateResourceException("Book", "ISBN", isbn);
        }

        Author author = authorRepository.findById(request.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author", request.authorId()));

        Book saved = bookRepository.save(bookMapper.toEntity(request, author));
        return bookMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));

        String isbn = request.isbn().trim();
        if (bookRepository.existsByIsbnAndIdNot(isbn, id)) {
            throw new DuplicateResourceException("Book", "ISBN", isbn);
        }

        Author author = authorRepository.findById(request.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author", request.authorId()));

        // Copies currently out on loan cannot vanish because the total shrank.
        int borrowedCopies = book.getBorrowedCopies();
        int newTotalCopies = request.totalCopies();
        if (newTotalCopies < borrowedCopies) {
            throw new BusinessRuleException("Total copies cannot be lower than the "
                    + borrowedCopies + " copy(ies) currently on loan");
        }

        bookMapper.updateEntity(book, request, author);
        book.setTotalCopies(newTotalCopies);
        book.setAvailableCopies(newTotalCopies - borrowedCopies);

        return bookMapper.toResponse(bookRepository.save(book));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));

        if (loanRepository.existsByBookIdAndStatus(id, LoanStatus.ACTIVE)) {
            throw new BusinessRuleException("Book cannot be deleted while copies are on loan");
        }

        long loanHistory = loanRepository.countByBookId(id);
        if (loanHistory > 0) {
            throw new BusinessRuleException("Book cannot be deleted: " + loanHistory
                    + " loan record(s) reference it");
        }

        bookRepository.delete(book);
    }
}
