package com.ortecfinance.tasklist.web.service;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.dto.TaskDTO;
import com.ortecfinance.tasklist.repository.TaskRepository;
import com.ortecfinance.tasklist.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectService projectService;

    @InjectMocks
    private TaskServiceImpl taskService;

    @Test
    void testSaveWithInvalidInput() {
        taskService.save("", "Valid Description");
        taskService.save("123", "");
        taskService.save("", "");

        verifyNoInteractions(projectService, taskRepository);
    }

    @Test
    void testSaveWithNullValues() {
        taskService.save(null, null);
        verifyNoInteractions(projectService, taskRepository);

        taskService.save(null, "Description");
        verifyNoInteractions(projectService, taskRepository);

        taskService.save("123", null);
        verifyNoInteractions(projectService, taskRepository);
    }

    @Test
    void testSaveWithValidInput() {
        final var projectId = "123";
        final var description = "Valid Description";
        final var projectIdLong = Long.parseLong(projectId);
        final var taskDTO = new TaskDTO();
        when(projectService.findById(projectIdLong)).thenReturn(new ProjectDTO());
        when(taskRepository.save(projectIdLong, description)).thenReturn(taskDTO);

        taskService.save(projectId, description);

        verify(projectService, times(2)).findById(projectIdLong);
        verify(taskRepository, times(1)).save(projectIdLong, description);
        verify(projectService, times(1)).update(projectIdLong, taskDTO);
    }

    @Test
    void testSaveThrowsExceptionOnInvalidProjectId() {
        final var invalidProjectId = "invalid";
        final var description = "Description";

        taskService.save(invalidProjectId, description);

        verifyNoInteractions(projectService, taskRepository);
    }

    @Test
    void testSaveWhenTaskRepositorySaveReturnsNull() {
        final var projectId = "123";
        final var description = "Description";
        final var projectIdLong = Long.parseLong(projectId);

        when(projectService.findById(projectIdLong)).thenReturn(new ProjectDTO());
        when(taskRepository.save(projectIdLong, description)).thenReturn(null);

        taskService.save(projectId, description);

        verify(projectService, times(2)).findById(projectIdLong);
        verify(taskRepository, times(1)).save(projectIdLong, description);
        verify(projectService, times(1)).update(anyLong(), any());
    }
}