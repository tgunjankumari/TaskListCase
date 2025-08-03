package com.ortecfinance.tasklist.repository;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryProjectRepositoryImpl implements ProjectRepository {

    private final List<ProjectDTO> projectDTOS = new ArrayList<>();
    private int nextId = 1;

    @Override
    public void save(final String name) {
        final var projectDTO = new ProjectDTO();
        projectDTO.setId(nextId++);
        projectDTO.setName(name);
        projectDTOS.add(projectDTO);
    }

    @Override
    public Optional<List<ProjectDTO>> findAll() {
        return Optional.of(projectDTOS);
    }

}
