package com.labledger.service;

import com.labledger.dto.PatientDtos.PatientRequest;
import com.labledger.entity.Patient;
import com.labledger.exception.ResourceNotFoundException;
import com.labledger.repository.PatientRepository;
import com.labledger.util.CodeGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public Page<Patient> list(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return patientRepository.findAll(pageable);
        }
        return patientRepository.search(query, pageable);
    }

    public Patient get(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + id));
    }

    public Patient create(PatientRequest request) {
        Patient patient = new Patient();
        apply(patient, request);
        String code;
        do {
            code = CodeGenerator.generate("PT");
        } while (patientRepository.existsByPatientCode(code));
        patient.setPatientCode(code);
        return patientRepository.save(patient);
    }

    public Patient update(Long id, PatientRequest request) {
        Patient patient = get(id);
        apply(patient, request);
        return patientRepository.save(patient);
    }

    public void delete(Long id) {
        Patient patient = get(id);
        patientRepository.delete(patient);
    }

    private void apply(Patient patient, PatientRequest request) {
        patient.setFirstName(request.firstName());
        patient.setLastName(request.lastName());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());
        patient.setPhone(request.phone());
        patient.setEmail(request.email());
        patient.setAddress(request.address());
    }
}
