package com.libraryloans.repository;

import com.libraryloans.domain.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    Optional<Loan> findTopByBookIdOrderByFinishDateDesc(Long bookId);
    List<Loan> findByBookId(Long bookId);
}
