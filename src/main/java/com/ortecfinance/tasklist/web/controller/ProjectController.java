package com.ortecfinance.tasklist.web.controller;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.service.ProjectService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public List<ProjectDTO> getProjects() {
        return projectService.findAll().orElse(List.of());
    }

    @PostMapping
    public ResponseEntity<Void> createProject(@Valid @RequestBody final String projectName) {
        projectService.save(projectName);
        return ResponseEntity.ok().build();
    }
}
