package com.ortecfinance.tasklist.web.service;

import com.ortecfinance.tasklist.repository.TaskRepository;
import com.ortecfinance.tasklist.service.AbstractTaskService;
import com.ortecfinance.tasklist.service.ProjectService;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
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
        if (StringUtils.isBlank(projectId) || StringUtils.isBlank(description)) {
            // Running short of time, in reality custom exceptions should be thrown with detailed message
            log.error("Invalid input");
            return;
        }
        long projectIdLong = 0;
        try {
            projectIdLong = Long.parseLong(projectId);
        } catch (NumberFormatException e) {
            log.error("Invalid input");
            return;
        }
        projectService.findById(projectIdLong);
        final var taskDTO = taskRepository.save(projectIdLong, description);
        projectService.update(projectIdLong, taskDTO);
    }

}
