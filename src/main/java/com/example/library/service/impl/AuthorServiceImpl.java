package com.example.library.service.impl;

import com.example.library.dto.author.AuthorDetailResponse;
import com.example.library.dto.author.AuthorRequest;
import com.example.library.dto.author.AuthorResponse;
import com.example.library.dto.common.PageResponse;
import com.example.library.entity.Author;
import com.example.library.exception.BusinessRuleException;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.mapper.AuthorMapper;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.service.AuthorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(readOnly = true)
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final AuthorMapper authorMapper;

    public AuthorServiceImpl(AuthorRepository authorRepository,
                             BookRepository bookRepository,
                             AuthorMapper authorMapper) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.authorMapper = authorMapper;
    }

    @Override
    public PageResponse<AuthorResponse> findAll(String lastName, Pageable pageable) {
        Page<Author> page = StringUtils.hasText(lastName)
                ? authorRepository.findByLastNameContainingIgnoreCase(lastName.trim(), pageable)
                : authorRepository.findAll(pageable);

        return PageResponse.from(page.map(authorMapper::toResponse));
    }

    @Override
    public AuthorDetailResponse findById(Long id) {
        Author author = authorRepository.findWithBooksById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", id));

        return authorMapper.toDetailResponse(author);
    }

    @Override
    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        String firstName = request.firstName().trim();
        String lastName = request.lastName().trim();

        if (authorRepository.existsByFirstNameIgnoreCaseAndLastNameIgnoreCase(firstName, lastName)) {
            throw new DuplicateResourceException(
                    "Author already exists with name: " + firstName + " " + lastName);
        }

        Author saved = authorRepository.save(authorMapper.toEntity(request));
        return authorMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", id));

        authorMapper.updateEntity(author, request);
        // Managed entity: the flush at commit writes the UPDATE, no save() needed,
        // but calling it keeps the intent explicit.
        return authorMapper.toResponse(authorRepository.save(author));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", id));

        long bookCount = bookRepository.countByAuthorId(id);
        if (bookCount > 0) {
            throw new BusinessRuleException(
                    "Author cannot be deleted: " + bookCount + " book(s) still reference this author");
        }

        authorRepository.delete(author);
    }
}
