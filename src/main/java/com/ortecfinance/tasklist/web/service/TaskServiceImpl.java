package com.ortecfinance.tasklist.web.service;

import com.ortecfinance.tasklist.repository.TaskRepository;
import com.ortecfinance.tasklist.service.AbstractTaskService;
import com.ortecfinance.tasklist.service.ProjectService;
import org.springframework.stereotype.Service;

@Service
public class TaskServiceImpl extends AbstractTaskService {

    private final ProjectService projectService;
    private final TaskRepository taskRepository;

    public TaskServiceImpl(TaskRepository taskRepository, ProjectService projectService) {
        super(taskRepository, projectService);
        this.projectService = projectService;
        this.taskRepository = taskRepository;
    }

    @Override
    public void save(final String projectId, final String description) {
        final var projectIdLong = Long.parseLong(projectId);
        System.out.println("project id: " + projectIdLong);
        projectService.findById(projectIdLong);
        final var taskDTO = taskRepository.save(projectIdLong, description);
        System.out.println("saved "+taskDTO);
        projectService.update(projectIdLong, taskDTO);
        System.out.println(projectService.findById(projectIdLong));
    }

}
