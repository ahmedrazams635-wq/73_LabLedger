package com.labledger.service;

import com.labledger.entity.Patient;
import com.labledger.entity.Sample;
import com.labledger.entity.User;
import com.labledger.entity.enums.SampleStatus;
import com.labledger.exception.BadRequestException;
import com.labledger.exception.ResourceNotFoundException;
import com.labledger.repository.PatientRepository;
import com.labledger.repository.SampleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SampleServiceTest {

    @Mock
    private SampleRepository sampleRepository;
    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private SampleService sampleService;

    private Sample sample;

    @BeforeEach
    void setUp() {
        sample = new Sample();
        sample.setId(1L);
        sample.setSampleCode("SMP-20260101-000001");
        sample.setStatus(SampleStatus.REGISTERED);
        Patient patient = new Patient();
        patient.setId(1L);
        sample.setPatient(patient);
    }

    @Test
    void allowsValidStatusTransition() {
        when(sampleRepository.findById(1L)).thenReturn(Optional.of(sample));
        when(sampleRepository.save(any(Sample.class))).thenAnswer(inv -> inv.getArgument(0));

        Sample updated = sampleService.updateStatus(1L, SampleStatus.COLLECTED, new User());

        assertThat(updated.getStatus()).isEqualTo(SampleStatus.COLLECTED);
        assertThat(updated.getCollectedAt()).isNotNull();
    }

    @Test
    void rejectsInvalidStatusTransition() {
        when(sampleRepository.findById(1L)).thenReturn(Optional.of(sample));

        assertThatThrownBy(() -> sampleService.updateStatus(1L, SampleStatus.COMPLETED, new User()))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void throwsWhenSampleMissing() {
        when(sampleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sampleService.get(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
