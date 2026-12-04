package com.labledger.service;

import com.labledger.dto.TestResultDtos.RecordResultRequest;
import com.labledger.entity.*;
import com.labledger.entity.enums.ResultFlag;
import com.labledger.entity.enums.TestRequestStatus;
import com.labledger.repository.TestRequestRepository;
import com.labledger.repository.TestResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TestResultServiceTest {

    @Mock
    private TestResultRepository testResultRepository;
    @Mock
    private TestRequestRepository testRequestRepository;

    @InjectMocks
    private TestResultService testResultService;

    private TestRequest testRequest;

    @BeforeEach
    void setUp() {
        TestType testType = new TestType();
        testType.setReferenceRangeLow(70.0);
        testType.setReferenceRangeHigh(99.0);
        testType.setUnit("mg/dL");

        testRequest = new TestRequest();
        testRequest.setId(1L);
        testRequest.setTestType(testType);
        testRequest.setStatus(TestRequestStatus.ASSIGNED);

        when(testRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
        when(testRequestRepository.save(any(TestRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(testResultRepository.findByTestRequestId(1L)).thenReturn(Optional.empty());
        when(testResultRepository.save(any(TestResult.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void flagsNormalResultWithinRange() {
        var result = testResultService.record(new RecordResultRequest(1L, "85", null, null), new User());
        assertThat(result.getFlag()).isEqualTo(ResultFlag.NORMAL);
    }

    @Test
    void flagsHighResultAboveRange() {
        var result = testResultService.record(new RecordResultRequest(1L, "110", null, null), new User());
        assertThat(result.getFlag()).isEqualTo(ResultFlag.HIGH);
    }

    @Test
    void flagsCriticalResultFarAboveRange() {
        var result = testResultService.record(new RecordResultRequest(1L, "200", null, null), new User());
        assertThat(result.getFlag()).isEqualTo(ResultFlag.CRITICAL);
    }

    @Test
    void recordingMovesTestRequestToInProgress() {
        testResultService.record(new RecordResultRequest(1L, "85", null, null), new User());
        assertThat(testRequest.getStatus()).isEqualTo(TestRequestStatus.IN_PROGRESS);
    }
}
