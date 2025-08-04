package com.ortecfinance.tasklist.console.service;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.dto.TaskDTO;
import com.ortecfinance.tasklist.repository.TaskRepository;
import com.ortecfinance.tasklist.service.ProjectService;
import com.ortecfinance.tasklist.web.service.TaskServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsoleTaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectService projectService;

    @InjectMocks
    private ConsoleTaskServiceImpl taskService;

    @Test
    void testSave_ValidProjectNameAndDescription_TaskSaved() {
        final var projectName = "TestProject";
        final var description = "Test Description";
        var projectId = 1L;

        final var projectDTO = new ProjectDTO();
        projectDTO.setId(projectId);
        projectDTO.setName(projectName);

        when(projectService.findByName(projectName)).thenReturn(projectDTO);

        taskService.save(projectName, description);

        verify(projectService, times(1)).findByName(projectName);
        verify(taskRepository, times(1)).save(projectId, description);
    }

    @Test
    void testSave_ProjectNameNotFound_ExceptionThrown() {
        final var invalidProjectName = "InvalidProject";
        when(projectService.findByName(invalidProjectName)).thenReturn(null);

        assertThrows(
                NullPointerException.class,
                () -> taskService.save(invalidProjectName, "Some Description")
        );

        verify(projectService, times(1)).findByName(invalidProjectName);
        verify(taskRepository, never()).save(anyLong(), anyString());
    }

    @Test
    void testSave_DescriptionIsNull_NoTaskSaved() {
        final var projectName = "TestProject";
        final var projectDTO = new ProjectDTO();
        projectDTO.setId(1L);
        projectDTO.setName(projectName);

        when(projectService.findByName(projectName)).thenReturn(projectDTO);

        taskService.save(projectName, null);

        verify(projectService, times(1)).findByName(projectName);
        verify(taskRepository, never()).save(anyLong(), anyString());
    }
}