package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.TaskDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TaskServiceImpl implements TaskService {

    @Override
    public void save(String projectName, String description) {

    }

    @Override
    public void check(long taskId) {

    }

    @Override
    public Optional<List<TaskDTO>> findTasksDueToday() {
        return Optional.empty();
    }

    @Override
    public Optional<List<TaskDTO>> findTasksGroupedByDeadline() {
        return Optional.empty();
    }

    @Override
    public void setDeadline(long taskId, LocalDate deadline) {

    }

    @Override
    public void uncheck(long taskId) {

    }
}
