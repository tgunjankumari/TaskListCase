package com.ortecfinance.tasklist.repository;

import com.ortecfinance.tasklist.dto.ProjectDTO;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository {

    Optional<List<ProjectDTO>> findAll();

    ProjectDTO findByName(String name);

    ProjectDTO findById(long id);

    void save(String name);
}
