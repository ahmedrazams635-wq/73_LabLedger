package com.labledger.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

@Entity
@Table(name = "test_types")
public class TestType extends BaseEntity {

    @Column(nullable = false, unique = true, length = 32)
    private String code;

    @NotBlank
    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 64)
    private String category;

    @Column(length = 32)
    private String unit;

    @Column(name = "reference_range_low")
    private Double referenceRangeLow;

    @Column(name = "reference_range_high")
    private Double referenceRangeHigh;

    @Column(name = "reference_range_text", length = 128)
    private String referenceRangeText;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean active = true;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Double getReferenceRangeLow() { return referenceRangeLow; }
    public void setReferenceRangeLow(Double referenceRangeLow) { this.referenceRangeLow = referenceRangeLow; }
    public Double getReferenceRangeHigh() { return referenceRangeHigh; }
    public void setReferenceRangeHigh(Double referenceRangeHigh) { this.referenceRangeHigh = referenceRangeHigh; }
    public String getReferenceRangeText() { return referenceRangeText; }
    public void setReferenceRangeText(String referenceRangeText) { this.referenceRangeText = referenceRangeText; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
