package com.example.library.repository;

import com.example.library.entity.Loan;
import com.example.library.entity.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    @Override
    @EntityGraph(attributePaths = {"book", "member"})
    Page<Loan> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"book", "member"})
    Optional<Loan> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"book", "member"})
    Page<Loan> findByMemberId(Long memberId, Pageable pageable);

    @EntityGraph(attributePaths = {"book", "member"})
    Page<Loan> findByStatus(LoanStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"book", "member"})
    Page<Loan> findByMemberIdAndStatus(Long memberId, LoanStatus status, Pageable pageable);

    long countByMemberIdAndStatus(Long memberId, LoanStatus status);

    long countByBookId(Long bookId);

    long countByMemberId(Long memberId);

    boolean existsByBookIdAndMemberIdAndStatus(Long bookId, Long memberId, LoanStatus status);

    boolean existsByBookIdAndStatus(Long bookId, LoanStatus status);

    boolean existsByMemberIdAndStatus(Long memberId, LoanStatus status);
}
