package com.ecoembes.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ecoembes.dao.IEmployeeRepository;
import com.ecoembes.dao.IPlantRepository;
import com.ecoembes.domain.Employee;
import com.ecoembes.domain.Plant;

/** Demo catalog and employees, inserted only when missing. */
@Component
public class EcoembesDataInitializer implements CommandLineRunner {
    private final IEmployeeRepository employeeRepository;
    private final IPlantRepository plantRepository;

    public EcoembesDataInitializer(IEmployeeRepository employeeRepository, IPlantRepository plantRepository) {
        this.employeeRepository = employeeRepository;
        this.plantRepository = plantRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!employeeRepository.existsById("EMP-001")) {
            employeeRepository.save(new Employee("EMP-001", "empleado@ecoembes.com", "123456"));
        }
        if (!employeeRepository.existsById("EMP-002")) {
            employeeRepository.save(new Employee("EMP-002", "admin@ecoembes.com", "admin123"));
        }
        if (!plantRepository.existsById("PL-01")) {
            plantRepository.save(new Plant("PL-01", "PlasSB Ltd."));
        }
        if (!plantRepository.existsById("PL-02")) {
            plantRepository.save(new Plant("PL-02", "ContSocket Ltd."));
        }
    }
}
