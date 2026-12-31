package com.murlidhar.payrollservice.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.murlidhar.payrollservice.common.ApiResponse;
import com.murlidhar.payrollservice.dto.PayrollRequestDTO;
import com.murlidhar.payrollservice.model.Payroll;
import com.murlidhar.payrollservice.service.PayrollService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {
    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @GetMapping
    public ApiResponse<List<Payroll>> getPayrolls() {
        return new ApiResponse<>(payrollService.getPayrolls(), "Payroll records retrieved successfully");
    }

    @GetMapping("/{id}")
    public ApiResponse<Payroll> getPayroll(@PathVariable Long id) {
        return new ApiResponse<>(payrollService.getPayrollById(id), "Payroll record retrieved successfully");
    }

    @PostMapping
    public ApiResponse<Payroll> createPayroll(@Valid @RequestBody PayrollRequestDTO request) {
        return new ApiResponse<>(payrollService.createPayroll(request), "Payroll record created successfully");
    }

    @PutMapping("/{id}")
    public ApiResponse<Payroll> updatePayroll(@PathVariable Long id,
            @Valid @RequestBody PayrollRequestDTO request) {
        return new ApiResponse<>(payrollService.updatePayroll(id, request),
                "Payroll record updated successfully");
    }

    @PatchMapping("/{id}")
    public ApiResponse<Payroll> patchPayroll(@PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        return new ApiResponse<>(payrollService.patchPayroll(id, updates),
                "Payroll record updated successfully");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePayroll(@PathVariable Long id) {
        payrollService.deletePayroll(id);
        return new ApiResponse<>(null, "Payroll record deleted successfully");
    }
}
