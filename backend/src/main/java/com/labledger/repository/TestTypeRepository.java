package com.labledger.repository;

import com.labledger.entity.TestType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestTypeRepository extends JpaRepository<TestType, Long> {
    boolean existsByCode(String code);
    Page<TestType> findByActiveTrue(Pageable pageable);
}
