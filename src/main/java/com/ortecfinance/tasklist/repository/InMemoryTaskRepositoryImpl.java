package com.ortecfinance.tasklist.repository;

import com.ortecfinance.tasklist.dto.TaskDTO;
import com.ortecfinance.tasklist.exception.EntityNotFoundException;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class InMemoryTaskRepositoryImpl implements TaskRepository {

    private final List<TaskDTO> taskDTOS = new LinkedList<>();
    private int nextId = 1;

    @Override
    public TaskDTO save(long projectId, String description) {
        final var taskDTO = new TaskDTO();
        taskDTO.setId(nextId++);
        taskDTO.setDescription(description);
        taskDTO.setProjectId(projectId);
        taskDTOS.add(taskDTO);
        return taskDTO;
    }

    @Override
    public void check(long id) {
        final var taskDTO = getTask(id);
        taskDTO.setChecked(true);
    }

    @Override
    public Optional<List<TaskDTO>> findTasksDueToday() {
        final var today = LocalDate.now();
        final var todaysTaskDTOS = taskDTOS.stream()
                .filter(taskDTO -> today.equals(taskDTO.getDeadline()))
                .toList();
        return Optional.of(todaysTaskDTOS);

    }

    @Override
    public Optional<List<TaskDTO>> findTasksGroupedByDeadline() {
        List<TaskDTO> sortedTaskDTOS = taskDTOS.stream()
                .sorted(Comparator
                        .comparing(TaskDTO::getDeadline, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(TaskDTO::getProjectId))
                .collect(Collectors.toList());
        return Optional.of(sortedTaskDTOS);
    }

    @Override
    public void setDeadline(long id, LocalDate deadline) {
        final var taskDTO = getTask(id);
        taskDTO.setDeadline(deadline);
    }

    @Override
    public void uncheck(long id) {
        final var taskDTO = getTask(id);
        taskDTO.setChecked(false);
    }

    private TaskDTO getTask(final long id) {
        return taskDTOS.stream()
                .filter(taskDTO -> id == taskDTO.getId())
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Task", id));
    }
}
