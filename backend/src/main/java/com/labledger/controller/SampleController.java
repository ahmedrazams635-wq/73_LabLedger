package com.labledger.controller;

import com.labledger.dto.SampleDtos.SampleRequest;
import com.labledger.dto.SampleDtos.SampleStatusUpdateRequest;
import com.labledger.entity.Sample;
import com.labledger.entity.enums.SampleStatus;
import com.labledger.security.UserPrincipal;
import com.labledger.service.SampleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/samples")
public class SampleController {

    private final SampleService sampleService;

    public SampleController(SampleService sampleService) {
        this.sampleService = sampleService;
    }

    @GetMapping
    public ResponseEntity<Page<Sample>> list(@RequestParam(required = false) String q,
                                              @RequestParam(required = false) SampleStatus status,
                                              Pageable pageable) {
        return ResponseEntity.ok(sampleService.list(q, status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Sample> get(@PathVariable Long id) {
        return ResponseEntity.ok(sampleService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_TECHNICIAN','LAB_MANAGER')")
    public ResponseEntity<Sample> register(@Valid @RequestBody SampleRequest request,
                                            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(sampleService.register(request, principal.getUser()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_TECHNICIAN','LAB_MANAGER')")
    public ResponseEntity<Sample> updateStatus(@PathVariable Long id,
                                                @Valid @RequestBody SampleStatusUpdateRequest request,
                                                @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(sampleService.updateStatus(id, request.status(), principal.getUser()));
    }
}
