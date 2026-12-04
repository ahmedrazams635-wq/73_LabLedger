package com.labledger.controller;

import com.labledger.dto.TestTypeDtos.TestTypeRequest;
import com.labledger.entity.TestType;
import com.labledger.service.TestTypeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test-types")
public class TestTypeController {

    private final TestTypeService testTypeService;

    public TestTypeController(TestTypeService testTypeService) {
        this.testTypeService = testTypeService;
    }

    @GetMapping
    public ResponseEntity<Page<TestType>> list(@RequestParam(defaultValue = "true") boolean activeOnly, Pageable pageable) {
        return ResponseEntity.ok(testTypeService.list(activeOnly, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestType> get(@PathVariable Long id) {
        return ResponseEntity.ok(testTypeService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER')")
    public ResponseEntity<TestType> create(@Valid @RequestBody TestTypeRequest request) {
        return ResponseEntity.ok(testTypeService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER')")
    public ResponseEntity<TestType> update(@PathVariable Long id, @Valid @RequestBody TestTypeRequest request) {
        return ResponseEntity.ok(testTypeService.update(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER')")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        testTypeService.setActive(id, false);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER')")
    public ResponseEntity<Void> activate(@PathVariable Long id) {
        testTypeService.setActive(id, true);
        return ResponseEntity.noContent().build();
    }
}
