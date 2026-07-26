package com.example.library.service;

import com.example.library.dto.author.AuthorDetailResponse;
import com.example.library.dto.author.AuthorRequest;
import com.example.library.dto.author.AuthorResponse;
import com.example.library.dto.common.PageResponse;
import org.springframework.data.domain.Pageable;

public interface AuthorService {

    PageResponse<AuthorResponse> findAll(String lastName, Pageable pageable);

    AuthorDetailResponse findById(Long id);

    AuthorResponse create(AuthorRequest request);

    AuthorResponse update(Long id, AuthorRequest request);

    void delete(Long id);
}
