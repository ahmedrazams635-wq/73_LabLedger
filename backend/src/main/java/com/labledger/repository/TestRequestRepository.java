package com.labledger.repository;

import com.labledger.entity.TestRequest;
import com.labledger.entity.enums.TestRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestRequestRepository extends JpaRepository<TestRequest, Long> {
    Page<TestRequest> findByStatus(TestRequestStatus status, Pageable pageable);
    Page<TestRequest> findByAssignedTechnicianId(Long technicianId, Pageable pageable);
    Page<TestRequest> findBySampleId(Long sampleId, Pageable pageable);
    long countByStatus(TestRequestStatus status);
}
