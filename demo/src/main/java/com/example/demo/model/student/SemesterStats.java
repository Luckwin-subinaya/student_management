package com.example.demo.model.student;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Cumulative counters for one semester. Stored as columns of the students table. */
@Embeddable
public class SemesterStats {

    private Integer presentDays;
    private Integer workingDays;
    private BigDecimal percentage;

    public void add(int present, int working) {
        presentDays = (presentDays == null ? 0 : presentDays) + present;
        workingDays = (workingDays == null ? 0 : workingDays) + working;
        percentage = BigDecimal.valueOf(presentDays)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(workingDays), 2, RoundingMode.HALF_UP);
    }

    public Integer getPresentDays() { return presentDays; }
    public Integer getWorkingDays() { return workingDays; }
    public BigDecimal getPercentage() { return percentage; }
}