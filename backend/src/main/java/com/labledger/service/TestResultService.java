package com.labledger.service;

import com.labledger.dto.TestResultDtos.RecordResultRequest;
import com.labledger.entity.TestRequest;
import com.labledger.entity.TestResult;
import com.labledger.entity.User;
import com.labledger.entity.enums.ResultFlag;
import com.labledger.entity.enums.ResultStatus;
import com.labledger.entity.enums.TestRequestStatus;
import com.labledger.exception.BadRequestException;
import com.labledger.exception.ResourceNotFoundException;
import com.labledger.repository.TestRequestRepository;
import com.labledger.repository.TestResultRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class TestResultService {

    private final TestResultRepository testResultRepository;
    private final TestRequestRepository testRequestRepository;

    public TestResultService(TestResultRepository testResultRepository, TestRequestRepository testRequestRepository) {
        this.testResultRepository = testResultRepository;
        this.testRequestRepository = testRequestRepository;
    }

    public Page<TestResult> list(ResultStatus status, Pageable pageable) {
        return status != null ? testResultRepository.findByStatus(status, pageable) : testResultRepository.findAll(pageable);
    }

    public TestResult get(Long id) {
        return testResultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test result not found: " + id));
    }

    public TestResult getByTestRequest(Long testRequestId) {
        return testResultRepository.findByTestRequestId(testRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("No result recorded for test request: " + testRequestId));
    }

    public TestResult record(RecordResultRequest request, User performedBy) {
        TestRequest testRequest = testRequestRepository.findById(request.testRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Test request not found: " + request.testRequestId()));

        if (testRequest.getStatus() == TestRequestStatus.COMPLETED || testRequest.getStatus() == TestRequestStatus.CANCELLED) {
            throw new BadRequestException("Test request is already finalized");
        }

        TestResult result = testResultRepository.findByTestRequestId(testRequest.getId()).orElse(new TestResult());
        result.setTestRequest(testRequest);
        result.setResultValue(request.resultValue());
        String unit = request.unit() != null ? request.unit() : testRequest.getTestType().getUnit();
        result.setUnit(unit);
        result.setComments(request.comments());
        result.setPerformedBy(performedBy);
        result.setPerformedAt(LocalDateTime.now());
        result.setStatus(ResultStatus.PENDING_REVIEW);

        String refRangeText = testRequest.getTestType().getReferenceRangeText();
        Double low = testRequest.getTestType().getReferenceRangeLow();
        Double high = testRequest.getTestType().getReferenceRangeHigh();
        if (refRangeText != null && !refRangeText.isBlank()) {
            result.setReferenceRange(refRangeText);
        } else if (low != null && high != null) {
            result.setReferenceRange(low + " - " + high + (unit != null ? " " + unit : ""));
        }
        result.setFlag(calculateFlag(request.resultValue(), low, high));

        testRequest.setStatus(TestRequestStatus.IN_PROGRESS);
        testRequestRepository.save(testRequest);

        return testResultRepository.save(result);
    }

    public TestResult review(Long resultId, boolean approve, String comments, User reviewer) {
        TestResult result = get(resultId);
        if (result.getStatus() != ResultStatus.PENDING_REVIEW) {
            throw new BadRequestException("Result has already been reviewed");
        }
        result.setStatus(approve ? ResultStatus.APPROVED : ResultStatus.REJECTED);
        result.setReviewedBy(reviewer);
        result.setReviewedAt(LocalDateTime.now());
        if (comments != null && !comments.isBlank()) {
            result.setComments(comments);
        }
        testResultRepository.save(result);

        TestRequest testRequest = result.getTestRequest();
        testRequest.setStatus(approve ? TestRequestStatus.COMPLETED : TestRequestStatus.IN_PROGRESS);
        testRequestRepository.save(testRequest);

        return result;
    }

    private ResultFlag calculateFlag(String rawValue, Double low, Double high) {
        if (low == null || high == null) return ResultFlag.NORMAL;
        try {
            double value = Double.parseDouble(rawValue.trim());
            if (value < low * 0.5 || value > high * 1.5) return ResultFlag.CRITICAL;
            if (value < low) return ResultFlag.LOW;
            if (value > high) return ResultFlag.HIGH;
            return ResultFlag.NORMAL;
        } catch (NumberFormatException ex) {
            return ResultFlag.NORMAL;
        }
    }

    public long countByStatus(ResultStatus status) {
        return testResultRepository.countByStatus(status);
    }
}
