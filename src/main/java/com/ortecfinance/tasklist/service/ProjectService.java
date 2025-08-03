package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.ProjectDTO;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    void save(String name);

    Optional<List<ProjectDTO>> findAll();

    ProjectDTO findByName(String name);
}
