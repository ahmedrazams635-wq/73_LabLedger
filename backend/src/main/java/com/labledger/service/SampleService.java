package com.labledger.service;

import com.labledger.dto.SampleDtos.SampleRequest;
import com.labledger.entity.Patient;
import com.labledger.entity.Sample;
import com.labledger.entity.User;
import com.labledger.entity.enums.SampleStatus;
import com.labledger.exception.BadRequestException;
import com.labledger.exception.ResourceNotFoundException;
import com.labledger.repository.PatientRepository;
import com.labledger.repository.SampleRepository;
import com.labledger.util.CodeGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class SampleService {

    private static final Map<SampleStatus, Set<SampleStatus>> ALLOWED_TRANSITIONS = Map.of(
            SampleStatus.REGISTERED, Set.of(SampleStatus.COLLECTED, SampleStatus.REJECTED),
            SampleStatus.COLLECTED, Set.of(SampleStatus.RECEIVED, SampleStatus.REJECTED),
            SampleStatus.RECEIVED, Set.of(SampleStatus.PROCESSING, SampleStatus.REJECTED),
            SampleStatus.PROCESSING, Set.of(SampleStatus.COMPLETED, SampleStatus.REJECTED),
            SampleStatus.COMPLETED, Set.of(),
            SampleStatus.REJECTED, Set.of()
    );

    private final SampleRepository sampleRepository;
    private final PatientRepository patientRepository;

    public SampleService(SampleRepository sampleRepository, PatientRepository patientRepository) {
        this.sampleRepository = sampleRepository;
        this.patientRepository = patientRepository;
    }

    public Page<Sample> list(String query, SampleStatus status, Pageable pageable) {
        if (status != null) {
            return sampleRepository.findByStatus(status, pageable);
        }
        if (query != null && !query.isBlank()) {
            return sampleRepository.search(query, pageable);
        }
        return sampleRepository.findAll(pageable);
    }

    public Sample get(Long id) {
        return sampleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sample not found: " + id));
    }

    public Sample register(SampleRequest request, User registeredBy) {
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + request.patientId()));

        Sample sample = new Sample();
        sample.setPatient(patient);
        sample.setSampleType(request.sampleType());
        sample.setNotes(request.notes());
        sample.setStatus(SampleStatus.REGISTERED);
        sample.setRegisteredBy(registeredBy);

        String code;
        do {
            code = CodeGenerator.generate("SMP");
        } while (sampleRepository.existsBySampleCode(code));
        sample.setSampleCode(code);

        return sampleRepository.save(sample);
    }

    public Sample updateStatus(Long id, SampleStatus newStatus, User actor) {
        Sample sample = get(id);
        SampleStatus current = sample.getStatus();
        Set<SampleStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(newStatus)) {
            throw new BadRequestException("Cannot transition sample from " + current + " to " + newStatus);
        }
        sample.setStatus(newStatus);
        if (newStatus == SampleStatus.COLLECTED) {
            sample.setCollectedAt(LocalDateTime.now());
            sample.setCollectedBy(actor);
        } else if (newStatus == SampleStatus.RECEIVED) {
            sample.setReceivedAt(LocalDateTime.now());
        }
        return sampleRepository.save(sample);
    }

    public long countByStatus(SampleStatus status) {
        return sampleRepository.countByStatus(status);
    }
}
