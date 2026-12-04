package com.labledger.repository;

import com.labledger.entity.Sample;
import com.labledger.entity.enums.SampleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SampleRepository extends JpaRepository<Sample, Long> {

    boolean existsBySampleCode(String sampleCode);

    Page<Sample> findByStatus(SampleStatus status, Pageable pageable);

    @Query("select s from Sample s where lower(s.sampleCode) like lower(concat('%', :q, '%')) " +
           "or lower(s.patient.firstName) like lower(concat('%', :q, '%')) " +
           "or lower(s.patient.lastName) like lower(concat('%', :q, '%'))")
    Page<Sample> search(@Param("q") String query, Pageable pageable);

    long countByStatus(SampleStatus status);
}
