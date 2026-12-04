package com.labledger.controller;

import com.labledger.dto.TestRequestDtos.AssignTechnicianRequest;
import com.labledger.dto.TestRequestDtos.CreateTestRequest;
import com.labledger.entity.TestRequest;
import com.labledger.entity.enums.TestRequestStatus;
import com.labledger.security.UserPrincipal;
import com.labledger.service.TestRequestService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test-requests")
public class TestRequestController {

    private final TestRequestService testRequestService;

    public TestRequestController(TestRequestService testRequestService) {
        this.testRequestService = testRequestService;
    }

    @GetMapping
    public ResponseEntity<Page<TestRequest>> list(@RequestParam(required = false) TestRequestStatus status,
                                                   @RequestParam(required = false) Long technicianId,
                                                   Pageable pageable) {
        return ResponseEntity.ok(testRequestService.list(status, technicianId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestRequest> get(@PathVariable Long id) {
        return ResponseEntity.ok(testRequestService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_TECHNICIAN','LAB_MANAGER')")
    public ResponseEntity<TestRequest> create(@Valid @RequestBody CreateTestRequest request,
                                               @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(testRequestService.create(request, principal.getUser()));
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER')")
    public ResponseEntity<TestRequest> assign(@PathVariable Long id, @Valid @RequestBody AssignTechnicianRequest request) {
        return ResponseEntity.ok(testRequestService.assignTechnician(id, request.technicianId()));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER')")
    public ResponseEntity<TestRequest> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(testRequestService.updateStatus(id, TestRequestStatus.CANCELLED));
    }
}
