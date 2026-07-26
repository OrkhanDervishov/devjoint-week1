package com.example.library.service;

import com.example.library.dto.common.PageResponse;
import com.example.library.dto.member.MemberRequest;
import com.example.library.dto.member.MemberResponse;
import com.example.library.entity.MembershipStatus;
import org.springframework.data.domain.Pageable;

public interface MemberService {

    PageResponse<MemberResponse> findAll(MembershipStatus status, Pageable pageable);

    MemberResponse findById(Long id);

    MemberResponse create(MemberRequest request);

    MemberResponse update(Long id, MemberRequest request);

    MemberResponse updateStatus(Long id, MembershipStatus status);

    void delete(Long id);
}
