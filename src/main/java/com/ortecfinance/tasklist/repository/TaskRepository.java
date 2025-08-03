package com.ortecfinance.tasklist.repository;

import com.ortecfinance.tasklist.dto.TaskDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    void save(long projectId, String description);

    void check(int id);

    Optional<List<TaskDTO>> findTasksDueToday();

    Optional<List<TaskDTO>> findTasksGroupedByDeadlineAndProjectNames();

    void setDeadline(long id, LocalDate deadline);

    void uncheck(long id);
}
