package com.labledger.repository;

import com.labledger.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    boolean existsByPatientCode(String patientCode);

    @Query("select p from Patient p where lower(p.firstName) like lower(concat('%', :q, '%')) " +
           "or lower(p.lastName) like lower(concat('%', :q, '%')) " +
           "or lower(p.patientCode) like lower(concat('%', :q, '%'))")
    Page<Patient> search(@Param("q") String query, Pageable pageable);
}
