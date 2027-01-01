package com.murlidhar.payrollservice.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.murlidhar.payrollservice.client.EmployeeClient;
import com.murlidhar.payrollservice.dto.PayrollRequestDTO;
import com.murlidhar.payrollservice.model.Payroll;
import com.murlidhar.payrollservice.repository.PayrollRepository;

@Service
public class PayrollService {
    private final PayrollRepository payrollRepository;
    private final EmployeeClient employeeClient;

    public PayrollService(PayrollRepository payrollRepository, EmployeeClient employeeClient) {
        this.payrollRepository = payrollRepository;
        this.employeeClient = employeeClient;
    }

    public List<Payroll> getPayrolls() {
        return payrollRepository.findAll();
    }

    public Payroll getPayrollById(Long id) {
        return payrollRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payroll not found"));
    }

    public Payroll createPayroll(PayrollRequestDTO request) {
        validateRequest(request);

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
        validateRequest(request);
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

        if (updates == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        if (updates.containsKey("employeeId")) {
            Object value = updates.get("employeeId");
            if (!(value instanceof Number employeeId)
                    || employeeId.longValue() <= 0
                    || employeeId.doubleValue() != employeeId.longValue()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Employee ID must be a positive integer");
            }
            validateEmployee(employeeId.longValue());
            payroll.setEmployeeId(employeeId.longValue());
        }

        if (updates.containsKey("basicSalary")) {
            payroll.setBasicSalary(validatePatchAmount("Basic salary", updates.get("basicSalary")));
        }
        if (updates.containsKey("bonus")) {
            payroll.setBonus(validatePatchAmount("Bonus", updates.get("bonus")));
        }
        if (updates.containsKey("deductions")) {
            payroll.setDeductions(validatePatchAmount("Deductions", updates.get("deductions")));
        }

        payroll.setBasicSalary(safeAmount(payroll.getBasicSalary()));
        payroll.setBonus(safeAmount(payroll.getBonus()));
        payroll.setDeductions(safeAmount(payroll.getDeductions()));
        validateAmounts(payroll.getBasicSalary(), payroll.getBonus(), payroll.getDeductions());

        payroll.setNetSalary(calculateNetSalary(
                payroll.getBasicSalary(), payroll.getBonus(), payroll.getDeductions()));
        return payrollRepository.save(payroll);
    }

    public void deletePayroll(Long id) {
        payrollRepository.delete(getPayrollById(id));
    }

    public BigDecimal calculateNetSalary(BigDecimal basicSalary, BigDecimal bonus, BigDecimal deductions) {
        BigDecimal safeBasicSalary = safeAmount(basicSalary);
        BigDecimal safeBonus = safeAmount(bonus);
        BigDecimal safeDeductions = safeAmount(deductions);
        return safeBasicSalary.add(safeBonus).subtract(safeDeductions);
    }

    private void validateRequest(PayrollRequestDTO request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        if (request.getEmployeeId() == null || request.getEmployeeId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Employee ID must be greater than zero");
        }
        validateEmployee(request.getEmployeeId());
        validateAmounts(request.getBasicSalary(), request.getBonus(), request.getDeductions());
    }

    private void validateEmployee(Long employeeId) {
        if (!employeeClient.employeeExists(employeeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Employee not found with ID:" + employeeId);
        }
    }

    private void validateAmounts(BigDecimal basicSalary, BigDecimal bonus, BigDecimal deductions) {
        if (basicSalary == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Basic salary is required");
        }
        if (basicSalary.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Basic salary cannot be negative");
        }
        if (safeAmount(bonus).signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bonus cannot be negative");
        }
        if (safeAmount(deductions).signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Deductions cannot be negative");
        }
    }

    private BigDecimal validatePatchAmount(String fieldName, Object value) {
        if (!(value instanceof Number number)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    fieldName + " must be a number");
        }
        BigDecimal amount = toBigDecimal(number);
        if (amount.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    fieldName + " cannot be negative");
        }
        return amount;
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount != null ? amount : BigDecimal.ZERO;
    }

    private BigDecimal toBigDecimal(Number value) {
        return new BigDecimal(value.toString());
    }
}
