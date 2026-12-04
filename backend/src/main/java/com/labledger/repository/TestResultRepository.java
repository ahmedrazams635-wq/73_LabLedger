package com.labledger.repository;

import com.labledger.entity.TestResult;
import com.labledger.entity.enums.ResultStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    Optional<TestResult> findByTestRequestId(Long testRequestId);
    Page<TestResult> findByStatus(ResultStatus status, Pageable pageable);
    long countByStatus(ResultStatus status);
}
