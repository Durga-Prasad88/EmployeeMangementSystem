package com.excelr.service;

import java.util.List;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.excelr.dto.EmployeeDTO;
import com.excelr.entity.Employee;
import com.excelr.mapper.EmployeeMapper;
import com.excelr.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository repo;
    private final EmployeeMapper mapper;
    private final SimpMessagingTemplate ws;

    public EmployeeService(EmployeeRepository repo, EmployeeMapper mapper, SimpMessagingTemplate ws) {
        this.repo = repo;
        this.mapper = mapper;
        this.ws = ws;
    }

    public List<EmployeeDTO> getAll() {
        return repo.findAll().stream()
                .map(mapper::toDTO)
                .toList();
    }

    public EmployeeDTO get(Long id) {
        return repo.findById(id)
                .map(mapper::toDTO)
                .orElse(null);
    }

    public EmployeeDTO create(EmployeeDTO dto) {
        Employee saved = repo.save(mapper.toEntity(dto));
        EmployeeDTO out = mapper.toDTO(saved);

        // Send only newly created employee
        ws.convertAndSend("/topic/employees", List.of(out));

        return out;
    }

    public EmployeeDTO update(Long id, EmployeeDTO dto) {
        Employee e = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        e.setName(dto.getName());
        e.setEmail(dto.getEmail());
        e.setPosition(dto.getPosition());
        e.setSalary(dto.getSalary());

        Employee updated = repo.save(e);
        EmployeeDTO out = mapper.toDTO(updated);

        // Send updated employee
        ws.convertAndSend("/topic/employees", List.of(out));

        return out;
    }

    public void delete(Long id) {
        repo.deleteById(id);

        // Send full updated list
        ws.convertAndSend("/topic/employees", getAll());
    }
}
