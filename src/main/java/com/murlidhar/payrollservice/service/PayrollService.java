package com.murlidhar.payrollservice.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.murlidhar.payrollservice.dto.PayrollRequestDTO;
import com.murlidhar.payrollservice.model.Payroll;
import com.murlidhar.payrollservice.repository.PayrollRepository;

@Service
public class PayrollService {
    private final PayrollRepository payrollRepository;

    public PayrollService(PayrollRepository payrollRepository) {
        this.payrollRepository = payrollRepository;
    }

    public List<Payroll> getPayrolls() {
        return payrollRepository.findAll();
    }

    public Payroll getPayrollById(Long id) {
        return payrollRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payroll not found"));
    }

    public Payroll createPayroll(PayrollRequestDTO request) {
        Payroll payroll = new Payroll();
        payroll.setEmployeeId(request.getEmployeeId());
        payroll.setBasicSalary(request.getBasicSalary());
        payroll.setBonus(request.getBonus());
        payroll.setDeductions(request.getDeductions());
        payroll.setNetSalary(calculateNetSalary(
                request.getBasicSalary(), request.getBonus(), request.getDeductions()));
        return payrollRepository.save(payroll);
    }

    public Payroll updatePayroll(Long id, PayrollRequestDTO request) {
        Payroll payroll = getPayrollById(id);
        payroll.setEmployeeId(request.getEmployeeId());
        payroll.setBasicSalary(request.getBasicSalary());
        payroll.setBonus(request.getBonus());
        payroll.setDeductions(request.getDeductions());
        payroll.setNetSalary(calculateNetSalary(
                request.getBasicSalary(), request.getBonus(), request.getDeductions()));
        return payrollRepository.save(payroll);
    }

    public Payroll patchPayroll(Long id, Map<String, Object> updates) {
        Payroll payroll = getPayrollById(id);

        if (updates.containsKey("employeeId") && updates.get("employeeId") instanceof Number employeeId) {
            if (employeeId.longValue() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee ID must be greater than zero");
            }
            payroll.setEmployeeId(employeeId.longValue());
        }
        if (updates.containsKey("basicSalary") && updates.get("basicSalary") instanceof Number basicSalary) {
            payroll.setBasicSalary(toBigDecimal(basicSalary));
        }
        if (updates.containsKey("bonus") && updates.get("bonus") instanceof Number bonus) {
            payroll.setBonus(toBigDecimal(bonus));
        }
        if (updates.containsKey("deductions") && updates.get("deductions") instanceof Number deductions) {
            payroll.setDeductions(toBigDecimal(deductions));
        }

        if (payroll.getBasicSalary().signum() < 0
                || payroll.getBonus().signum() < 0
                || payroll.getDeductions().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salary values cannot be negative");
        }

        payroll.setNetSalary(calculateNetSalary(
                payroll.getBasicSalary(), payroll.getBonus(), payroll.getDeductions()));
        return payrollRepository.save(payroll);
    }

    public void deletePayroll(Long id) {
        payrollRepository.delete(getPayrollById(id));
    }

    public BigDecimal calculateNetSalary(BigDecimal basicSalary, BigDecimal bonus, BigDecimal deductions) {
        BigDecimal safeBasicSalary = basicSalary != null ? basicSalary : BigDecimal.ZERO;
        BigDecimal safeBonus = bonus != null ? bonus : BigDecimal.ZERO;
        BigDecimal safeDeductions = deductions != null ? deductions : BigDecimal.ZERO;
        return safeBasicSalary.add(safeBonus).subtract(safeDeductions);
    }

    private BigDecimal toBigDecimal(Number value) {
        return new BigDecimal(value.toString());
    }
}
