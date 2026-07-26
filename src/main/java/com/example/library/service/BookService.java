package com.example.library.service;

import com.example.library.dto.book.BookRequest;
import com.example.library.dto.book.BookResponse;
import com.example.library.dto.common.PageResponse;
import org.springframework.data.domain.Pageable;

public interface BookService {

    PageResponse<BookResponse> findAll(String title, String genre, Long authorId, Boolean availableOnly, Pageable pageable);

    BookResponse findById(Long id);

    BookResponse create(BookRequest request);

    BookResponse update(Long id, BookRequest request);

    void delete(Long id);
}
