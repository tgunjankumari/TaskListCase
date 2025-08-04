package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.dto.TaskDTO;
import com.ortecfinance.tasklist.repository.TaskRepository;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

@AllArgsConstructor
public abstract class AbstractTaskService implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectService projectService;

    @Override
    public void check(final long taskId) {
        taskRepository.check(taskId);
    }

    @Override
    public Optional<TreeMap<LocalDate, TreeMap<String, List<TaskDTO>>>> findTasksDueToday() {
        final var tasksDueToday = taskRepository.findTasksDueToday();

        if (tasksDueToday.isEmpty()) {
            return Optional.empty();
        }

        final var projectNamesById = projectService.findAll()
                .orElse(List.of())
                .stream()
                .collect(Collectors.toMap(
                        ProjectDTO::getId,
                        ProjectDTO::getName
                ));

        final var groupedTasks = tasksDueToday.get().stream()
                .collect(Collectors.groupingBy(
                        TaskDTO::getDeadline,
                        TreeMap::new,
                        Collectors.groupingBy(
                                task -> projectNamesById.get(task.getProjectId()),
                                TreeMap::new,
                                Collectors.toList()
                        )
                ));

        return Optional.of(groupedTasks);

    }

    @Override
    public  Optional<TreeMap<LocalDate, TreeMap<String, List<TaskDTO>>>> findTasksGroupedByDeadline() {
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
        return Optional.of(groupedTasks);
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
