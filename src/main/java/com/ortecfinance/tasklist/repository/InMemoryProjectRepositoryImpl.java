package com.ortecfinance.tasklist.repository;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.dto.TaskDTO;
import com.ortecfinance.tasklist.exception.EntityNotFoundException;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryProjectRepositoryImpl implements ProjectRepository {

    private static final String ENTITY_NAME = "Project";
    private final List<ProjectDTO> projectDTOS = new ArrayList<>();
    private int nextId = 1;

    @Override
    public Optional<List<ProjectDTO>> findAll() {
        return Optional.of(projectDTOS);
    }

    @Override
    public ProjectDTO findById(long id) {
        return projectDTOS.stream()
                .filter(projectDTO -> projectDTO.getId() == id)
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(ENTITY_NAME, id));
    }

    @Override
    public ProjectDTO findByName(String name) {
        return projectDTOS.stream()
                .filter(projectDTO -> projectDTO.getName().equals(name))
                .findFirst().orElseThrow(() -> new EntityNotFoundException(ENTITY_NAME, name));
    }

    @Override
    public void save(final String name) {
        final var projectDTO = new ProjectDTO();
        projectDTO.setId(nextId++);
        projectDTO.setName(name);
        projectDTOS.add(projectDTO);
    }

}
