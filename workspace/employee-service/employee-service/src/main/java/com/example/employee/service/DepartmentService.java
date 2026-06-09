package com.example.employee.service;

import com.example.employee.repository.DepartmentRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final
    DepartmentRepository repository;

}