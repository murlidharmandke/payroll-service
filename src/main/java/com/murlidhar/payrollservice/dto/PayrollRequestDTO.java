package com.murlidhar.payrollservice.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class PayrollRequestDTO {

    @NotNull(message = "Employee ID is required")
    @Positive(message = "Employee ID must be greater than zero")
    private Long employeeId;

    @NotNull(message = "Basic salary is required")
    @PositiveOrZero(message = "Basic salary cannot be negative")
    private BigDecimal basicSalary;

    @PositiveOrZero(message = "Bonus cannot be negative")
    private BigDecimal bonus = BigDecimal.ZERO;

    @PositiveOrZero(message = "Deductions cannot be negative")
    private BigDecimal deductions = BigDecimal.ZERO;

    public PayrollRequestDTO() {
    }

    public PayrollRequestDTO(Long employeeId, BigDecimal basicSalary,
                             BigDecimal bonus, BigDecimal deductions) {
        this.employeeId = employeeId;
        this.basicSalary = basicSalary;
        this.bonus = bonus != null ? bonus : BigDecimal.ZERO;
        this.deductions = deductions != null ? deductions : BigDecimal.ZERO;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public BigDecimal getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(BigDecimal basicSalary) {
        this.basicSalary = basicSalary;
    }

    public BigDecimal getBonus() {
        return bonus;
    }

    public void setBonus(BigDecimal bonus) {
        this.bonus = bonus != null ? bonus : BigDecimal.ZERO;
    }

    public BigDecimal getDeductions() {
        return deductions;
    }

    public void setDeductions(BigDecimal deductions) {
        this.deductions = deductions != null ? deductions : BigDecimal.ZERO;
    }
}
