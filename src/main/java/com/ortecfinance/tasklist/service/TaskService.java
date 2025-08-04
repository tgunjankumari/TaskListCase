package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.TaskDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;

public interface TaskService {

    void save(String projectName, String description);

    void check(long taskId);

    Optional<TreeMap<LocalDate, TreeMap<String, List<TaskDTO>>>>
    findTasksDueToday();

    Optional<TreeMap<LocalDate, TreeMap<String, List<TaskDTO>>>> findTasksGroupedByDeadline();

    void setDeadline(long taskId, LocalDate deadline);

    void uncheck(long taskId);
}
