package com.ortecfinance.tasklist.console.service;

import com.ortecfinance.tasklist.repository.TaskRepository;
import com.ortecfinance.tasklist.service.AbstractTaskService;
import com.ortecfinance.tasklist.service.ProjectService;
import org.springframework.stereotype.Service;

@Service
public class ConsoleTaskServiceImpl extends AbstractTaskService {

    private final ProjectService projectService;
    private final TaskRepository taskRepository;

    public ConsoleTaskServiceImpl(TaskRepository taskRepository, ProjectService projectService) {
        super(taskRepository, projectService);
        this.projectService = projectService;
        this.taskRepository = taskRepository;
    }

    @Override
    public void save(final String projectName, final String description) {
        final var projectId = projectService.findByName(projectName).getId();
        final var taskDTO = taskRepository.save(projectId, description);
        projectService.update(projectId, taskDTO);
    }
}
