package com.ortecfinance.tasklist.web.controller;

import com.ortecfinance.tasklist.dto.TaskDTO;
import com.ortecfinance.tasklist.web.service.TaskServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.TreeMap;

@RestController
@AllArgsConstructor
@RequestMapping("/tasks")
public class TaskController {

    private final TaskServiceImpl taskService;

    @PostMapping("/{projectId}/task")
    public ResponseEntity<Void> createTask(final @PathVariable Long projectId, @RequestBody final String description) {
        taskService.save(String.valueOf(projectId), description);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<Void> updateTaskDeadline(@PathVariable Long taskId, @RequestParam("deadline") LocalDate deadline) {
        taskService.setDeadline(taskId, deadline);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/view_by_deadline")
    public ResponseEntity<TreeMap<LocalDate, TreeMap<String, List<TaskDTO>>>> getByDeadline() {
        final var optionalTasksGroupedByDeadline = taskService.findTasksGroupedByDeadline();
        return optionalTasksGroupedByDeadline.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok(new TreeMap<>()));
    }

}
