package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.dto.TaskDTO;
import com.ortecfinance.tasklist.repository.TaskRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectService projectService;

    @Override
    public void save(final String projectName, final String description) {
        final var projectId = projectService.findByName(projectName).getId();
        taskRepository.save(projectId, description);
    }

    @Override
    public void check(final long taskId) {
        taskRepository.check(taskId);
    }

    @Override
    public Optional<List<TaskDTO>> findTasksDueToday() {
        return taskRepository.findTasksDueToday();
    }

    @Override
    public Optional<List<TaskDTO>> findTasksGroupedByDeadline() {
        final var tasksGroupedByDeadline = taskRepository.findTasksGroupedByDeadline();

        if (tasksGroupedByDeadline.isEmpty()) {
            return Optional.empty();
        }

        final var projectNamesById = projectService.findAll()
                .orElse(List.of())
                .stream()
                .collect(Collectors.toMap(
                        ProjectDTO::getId,
                        ProjectDTO::getName
                ));

        final var groupedTasks = tasksGroupedByDeadline.get().stream()
                .collect(Collectors.groupingBy(
                        task -> task.getDeadline() != null ? task.getDeadline() : LocalDate.MAX,
                        TreeMap::new,
                        Collectors.groupingBy(
                                task -> projectNamesById.get(task.getProjectId()),
                                TreeMap::new,
                                Collectors.toList()
                        )
                ));

        final var sortedTaskDTOS = new ArrayList<TaskDTO>();
        groupedTasks.forEach((deadline, projectTasks) ->
                projectTasks.forEach((projectName, tasks) -> sortedTaskDTOS.addAll(tasks)));

        return Optional.of(sortedTaskDTOS);
    }

    @Override
    public void setDeadline(final long taskId, final LocalDate deadline) {
        taskRepository.setDeadline(taskId, deadline);
    }

    @Override
    public void uncheck(final long taskId) {
        taskRepository.uncheck(taskId);
    }
}
