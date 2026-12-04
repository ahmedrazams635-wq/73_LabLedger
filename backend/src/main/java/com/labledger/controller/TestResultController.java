package com.labledger.controller;

import com.labledger.dto.TestResultDtos.RecordResultRequest;
import com.labledger.dto.TestResultDtos.ReviewResultRequest;
import com.labledger.entity.TestResult;
import com.labledger.entity.enums.ResultStatus;
import com.labledger.security.UserPrincipal;
import com.labledger.service.PdfReportService;
import com.labledger.service.TestResultService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test-results")
public class TestResultController {

    private final TestResultService testResultService;
    private final PdfReportService pdfReportService;

    public TestResultController(TestResultService testResultService, PdfReportService pdfReportService) {
        this.testResultService = testResultService;
        this.pdfReportService = pdfReportService;
    }

    @GetMapping
    public ResponseEntity<Page<TestResult>> list(@RequestParam(required = false) ResultStatus status, Pageable pageable) {
        return ResponseEntity.ok(testResultService.list(status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestResult> get(@PathVariable Long id) {
        return ResponseEntity.ok(testResultService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_TECHNICIAN')")
    public ResponseEntity<TestResult> record(@Valid @RequestBody RecordResultRequest request,
                                              @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(testResultService.record(request, principal.getUser()));
    }

    @PatchMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER')")
    public ResponseEntity<TestResult> review(@PathVariable Long id, @Valid @RequestBody ReviewResultRequest request,
                                              @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(testResultService.review(id, request.approve(), request.comments(), principal.getUser()));
    }

    @GetMapping(value = "/{id}/report", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> report(@PathVariable Long id) {
        TestResult result = testResultService.get(id);
        byte[] pdf = pdfReportService.generateResultReport(result);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report-" + id + ".pdf")
                .body(pdf);
    }
}
