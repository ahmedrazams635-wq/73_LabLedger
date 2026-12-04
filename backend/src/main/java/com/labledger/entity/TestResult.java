package com.labledger.entity;

import com.labledger.entity.enums.ResultFlag;
import com.labledger.entity.enums.ResultStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_results")
public class TestResult extends BaseEntity {

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "test_request_id", nullable = false, unique = true)
    private TestRequest testRequest;

    @Column(name = "result_value", length = 64)
    private String resultValue;

    @Column(length = 32)
    private String unit;

    @Column(name = "reference_range", length = 128)
    private String referenceRange;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private ResultFlag flag;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private User performedBy;

    @Column(name = "performed_at")
    private LocalDateTime performedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private ResultStatus status = ResultStatus.PENDING_REVIEW;

    @Column(length = 512)
    private String comments;

    public TestRequest getTestRequest() { return testRequest; }
    public void setTestRequest(TestRequest testRequest) { this.testRequest = testRequest; }
    public String getResultValue() { return resultValue; }
    public void setResultValue(String resultValue) { this.resultValue = resultValue; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getReferenceRange() { return referenceRange; }
    public void setReferenceRange(String referenceRange) { this.referenceRange = referenceRange; }
    public ResultFlag getFlag() { return flag; }
    public void setFlag(ResultFlag flag) { this.flag = flag; }
    public User getPerformedBy() { return performedBy; }
    public void setPerformedBy(User performedBy) { this.performedBy = performedBy; }
    public LocalDateTime getPerformedAt() { return performedAt; }
    public void setPerformedAt(LocalDateTime performedAt) { this.performedAt = performedAt; }
    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User reviewedBy) { this.reviewedBy = reviewedBy; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public ResultStatus getStatus() { return status; }
    public void setStatus(ResultStatus status) { this.status = status; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
}
