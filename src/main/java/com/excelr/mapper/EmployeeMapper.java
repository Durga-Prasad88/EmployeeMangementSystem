package com.excelr.mapper;

import org.springframework.stereotype.Component;
import com.excelr.dto.EmployeeDTO;
import com.excelr.entity.Employee;   // ← THIS IMPORT MUST EXIST

@Component
public class EmployeeMapper {

    public EmployeeDTO toDTO(Employee e) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(e.getId());
        dto.setName(e.getName());
        dto.setEmail(e.getEmail());
        dto.setPosition(e.getPosition());
        dto.setSalary(e.getSalary());
        return dto;
    }

    public Employee toEntity(EmployeeDTO dto) {
        Employee e = new Employee();
        e.setName(dto.getName());
        e.setEmail(dto.getEmail());
        e.setPosition(dto.getPosition());
        e.setSalary(dto.getSalary());
        return e;
    }
}
