package com.murlidhar.payrollservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.murlidhar.payrollservice.model.Payroll;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

}
