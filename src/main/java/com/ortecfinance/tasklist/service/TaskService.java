package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.TaskDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskService {

    void save(String projectName, String description);

    void check(long taskId);

    Optional<List<TaskDTO>> findTasksDueToday();

    Optional<List<TaskDTO>> findTasksGroupedByDeadlineAndProjectNames();

    void setDeadline(long taskId, LocalDate deadline);

    void uncheck(long taskId);
}
