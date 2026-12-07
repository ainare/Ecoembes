package com.ecoembes.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ecoembes.dao.IEmployeeRepository;
import com.ecoembes.domain.Employee;

@Service
public class EmployeeService {

	private final IEmployeeRepository employeeRepository;

	public EmployeeService(IEmployeeRepository employeeRepository) {
		this.employeeRepository = employeeRepository;
	}

	public Optional<Employee> authenticate(String email, String password) {
		if (email == null || password == null) {
			return Optional.empty();
		}

		Optional<Employee> emp = employeeRepository.findByEmail(email);

		if (emp.isPresent() && emp.get().matchesPassword(password)) {
			return emp;
		}

		return Optional.empty();
	}
}
