package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.dto.TaskDTO;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    Optional<List<ProjectDTO>> findAll();

    ProjectDTO findByName(String name);

    ProjectDTO findById(Long id);

    void save(String name);

    void update(long id, TaskDTO taskDTO);
}
