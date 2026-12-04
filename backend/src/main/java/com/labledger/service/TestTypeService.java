package com.labledger.service;

import com.labledger.dto.TestTypeDtos.TestTypeRequest;
import com.labledger.entity.TestType;
import com.labledger.exception.DuplicateResourceException;
import com.labledger.exception.ResourceNotFoundException;
import com.labledger.repository.TestTypeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TestTypeService {

    private final TestTypeRepository testTypeRepository;

    public TestTypeService(TestTypeRepository testTypeRepository) {
        this.testTypeRepository = testTypeRepository;
    }

    public Page<TestType> list(boolean activeOnly, Pageable pageable) {
        return activeOnly ? testTypeRepository.findByActiveTrue(pageable) : testTypeRepository.findAll(pageable);
    }

    public TestType get(Long id) {
        return testTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test type not found: " + id));
    }

    public TestType create(TestTypeRequest request) {
        if (testTypeRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("Test type code already exists: " + request.code());
        }
        TestType type = new TestType();
        apply(type, request);
        return testTypeRepository.save(type);
    }

    public TestType update(Long id, TestTypeRequest request) {
        TestType type = get(id);
        apply(type, request);
        return testTypeRepository.save(type);
    }

    public void setActive(Long id, boolean active) {
        TestType type = get(id);
        type.setActive(active);
        testTypeRepository.save(type);
    }

    private void apply(TestType type, TestTypeRequest request) {
        type.setCode(request.code());
        type.setName(request.name());
        type.setCategory(request.category());
        type.setUnit(request.unit());
        type.setReferenceRangeLow(request.referenceRangeLow());
        type.setReferenceRangeHigh(request.referenceRangeHigh());
        type.setReferenceRangeText(request.referenceRangeText());
        type.setPrice(request.price());
    }
}
