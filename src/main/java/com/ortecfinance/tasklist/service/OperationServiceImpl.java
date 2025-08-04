package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.OperationInfoDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationServiceImpl implements OperationService {

    @Override
    public List<OperationInfoDTO> findAllHelpOptions() {
        return List.of(
                new OperationInfoDTO("show", "Display all projects and tasks", "show"),
                new OperationInfoDTO("add project", "Create a new project", "add project <project name>"),
                new OperationInfoDTO("add task", "Add a task to a project", "add task <project name> <task description>"),
                new OperationInfoDTO("check", "Mark a task as done", "check <task ID>"),
                new OperationInfoDTO("uncheck", "Mark a task as not done", "uncheck <task ID>"),
                new OperationInfoDTO("deadline", "Set task deadline", "deadline <task ID> <DD-MM-YYYY>"),
                new OperationInfoDTO("today", "Show tasks due today", "today"),
                new OperationInfoDTO("view-by-deadline", "Show tasks grouped by deadline", "view-by-deadline")
        );
    }
}
