package com.labledger.service;

import com.labledger.dto.TestRequestDtos.CreateTestRequest;
import com.labledger.entity.Sample;
import com.labledger.entity.TestRequest;
import com.labledger.entity.TestType;
import com.labledger.entity.User;
import com.labledger.entity.enums.Priority;
import com.labledger.entity.enums.TestRequestStatus;
import com.labledger.exception.BadRequestException;
import com.labledger.exception.ResourceNotFoundException;
import com.labledger.repository.SampleRepository;
import com.labledger.repository.TestRequestRepository;
import com.labledger.repository.TestTypeRepository;
import com.labledger.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TestRequestService {

    private final TestRequestRepository testRequestRepository;
    private final SampleRepository sampleRepository;
    private final TestTypeRepository testTypeRepository;
    private final UserRepository userRepository;

    public TestRequestService(TestRequestRepository testRequestRepository, SampleRepository sampleRepository,
                               TestTypeRepository testTypeRepository, UserRepository userRepository) {
        this.testRequestRepository = testRequestRepository;
        this.sampleRepository = sampleRepository;
        this.testTypeRepository = testTypeRepository;
        this.userRepository = userRepository;
    }

    public Page<TestRequest> list(TestRequestStatus status, Long technicianId, Pageable pageable) {
        if (status != null) return testRequestRepository.findByStatus(status, pageable);
        if (technicianId != null) return testRequestRepository.findByAssignedTechnicianId(technicianId, pageable);
        return testRequestRepository.findAll(pageable);
    }

    public TestRequest get(Long id) {
        return testRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test request not found: " + id));
    }

    public TestRequest create(CreateTestRequest request, User requestedBy) {
        Sample sample = sampleRepository.findById(request.sampleId())
                .orElseThrow(() -> new ResourceNotFoundException("Sample not found: " + request.sampleId()));
        TestType testType = testTypeRepository.findById(request.testTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Test type not found: " + request.testTypeId()));

        TestRequest testRequest = new TestRequest();
        testRequest.setSample(sample);
        testRequest.setTestType(testType);
        testRequest.setRequestedBy(requestedBy);
        testRequest.setPriority(request.priority() != null ? request.priority() : Priority.ROUTINE);
        testRequest.setStatus(TestRequestStatus.PENDING);
        return testRequestRepository.save(testRequest);
    }

    public TestRequest assignTechnician(Long id, Long technicianId) {
        TestRequest testRequest = get(id);
        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found: " + technicianId));
        testRequest.setAssignedTechnician(technician);
        testRequest.setStatus(TestRequestStatus.ASSIGNED);
        return testRequestRepository.save(testRequest);
    }

    public TestRequest updateStatus(Long id, TestRequestStatus status) {
        TestRequest testRequest = get(id);
        if (testRequest.getStatus() == TestRequestStatus.COMPLETED || testRequest.getStatus() == TestRequestStatus.CANCELLED) {
            throw new BadRequestException("Cannot update a finished test request");
        }
        testRequest.setStatus(status);
        return testRequestRepository.save(testRequest);
    }

    public long countByStatus(TestRequestStatus status) {
        return testRequestRepository.countByStatus(status);
    }
}
