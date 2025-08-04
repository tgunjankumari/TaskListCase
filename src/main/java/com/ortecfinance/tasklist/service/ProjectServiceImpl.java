package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.repository.ProjectRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    @Override
    public void save(final String name) {
        projectRepository.save(name);
    }

    @Override
    public Optional<List<ProjectDTO>> findAll() {
        return projectRepository.findAll();
    }

    @Override
    public ProjectDTO findByName(final String name) {
        return projectRepository.findByName(name);
    }
}
