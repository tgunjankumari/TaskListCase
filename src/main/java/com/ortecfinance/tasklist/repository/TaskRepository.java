package com.ortecfinance.tasklist.repository;

import com.ortecfinance.tasklist.dto.TaskDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    TaskDTO save(long projectId, String description);

    void check(long id);

    Optional<List<TaskDTO>> findTasksDueToday();

    Optional<List<TaskDTO>> findTasksGroupedByDeadline();

    void setDeadline(long id, LocalDate deadline);

    void uncheck(long id);
}
