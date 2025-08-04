package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.dto.TaskDTO;
import com.ortecfinance.tasklist.repository.TaskRepository;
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
class AbstractTaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectService projectService;

    @InjectMocks
    private TaskServiceImpl taskService;

    @Test
    void testCheck_TaskExists_TaskChecked() {
        final var taskId = 123L;

        doNothing().when(taskRepository).check(taskId);

        taskService.check(taskId);

        verify(taskRepository, times(1)).check(taskId);
    }

    @Test
    void testCheck_TaskDoesNotExist_NoException() {
        final var nonExistentTaskId = 999L;

        doNothing().when(taskRepository).check(nonExistentTaskId);

        assertDoesNotThrow(() -> taskService.check(nonExistentTaskId));

        verify(taskRepository, times(1)).check(nonExistentTaskId);
    }

    @Test
    void testFindTasksDueToday_ReturnsTasks() {
        final var task1 = new TaskDTO(1L, "Task 1", LocalDate.now(), false, 1L);
        final var task2 = new TaskDTO(2L, "Task 2", LocalDate.now(), false, 1L);
        when(taskRepository.findTasksDueToday()).thenReturn(Optional.of(List.of(task1, task2)));
        when(projectService.findAll()).thenReturn(Optional.of(List.of(
                new ProjectDTO("Project1", List.of(task1, task2), 1L)
        )));

        var result = taskService.findTasksDueToday();

        assertTrue(result.isPresent());
        var tasksForToday = result.get();
        assertEquals(1, tasksForToday.size());
        assertTrue(tasksForToday.containsKey(LocalDate.now()));
        var projectTasks = tasksForToday.get(LocalDate.now());
        assertTrue(projectTasks.containsKey("Project1"));
        assertEquals(2, projectTasks.get("Project1").size());
        verify(taskRepository, times(1)).findTasksDueToday();
        verify(projectService, times(1)).findAll();
    }


    @Test
    void testFindTasksDueToday_ReturnsEmptyList() {
        when(taskRepository.findTasksDueToday()).thenReturn(Optional.empty());

        var result = taskService.findTasksDueToday();

        assertTrue(result.isEmpty());
        verify(taskRepository, times(1)).findTasksDueToday();
    }

    @Test
    void testFindTasksGroupedByDeadline_ReturnsEmpty_WhenNoTasks() {
        when(taskRepository.findTasksGroupedByDeadline()).thenReturn(Optional.empty());

        var result = taskService.findTasksGroupedByDeadline();

        assertFalse(result.isPresent());
        verify(taskRepository, times(1)).findTasksGroupedByDeadline();
        verify(projectService, never()).findAll();
    }

    @Test
    void testSetDeadline_ValidTaskIdAndDeadline_DeadlineSet() {
        final var taskId = 123L;
        final var deadline = LocalDate.of(2025, 12, 25);

        doNothing().when(taskRepository).setDeadline(taskId, deadline);

        assertDoesNotThrow(() -> taskService.setDeadline(taskId, deadline));

        verify(taskRepository, times(1)).setDeadline(taskId, deadline);
    }

    @Test
    void testSetDeadline_TaskIdDoesNotExist_NoException() {
        final var nonExistentTaskId = 999L;
        final var deadline = LocalDate.of(2025, 12, 25);

        doNothing().when(taskRepository).setDeadline(nonExistentTaskId, deadline);

        assertDoesNotThrow(() -> taskService.setDeadline(nonExistentTaskId, deadline));

        verify(taskRepository, times(1)).setDeadline(nonExistentTaskId, deadline);
    }

    @Test
    void testUncheck_ValidTaskId_TaskUnchecked() {
        final var taskId = 123L;

        doNothing().when(taskRepository).uncheck(taskId);

        taskService.uncheck(taskId);

        verify(taskRepository, times(1)).uncheck(taskId);
    }

    @Test
    void testUncheck_TaskIdDoesNotExist_NoException() {
        final var nonExistentTaskId = 999L;

        doNothing().when(taskRepository).uncheck(nonExistentTaskId);

        assertDoesNotThrow(() -> taskService.uncheck(nonExistentTaskId));

        verify(taskRepository, times(1)).uncheck(nonExistentTaskId);
    }

    @Test
    void testFindTasksGroupedByDeadline_ReturnsTasksGroupedByDeadline() {
        final var task1 = new TaskDTO(1L, "Task1", LocalDate.of(2025, 8, 10), false, 1L);
        final var task2 = new TaskDTO(2L, "Task2", LocalDate.of(2025, 8, 10), false, 2L);
        final var task3 = new TaskDTO(3L, "Task3", LocalDate.of(2025, 8, 15), false, 1L);

        final var project1 = new ProjectDTO("Project1", List.of(task1, task3), 1L);
        final var project2 = new ProjectDTO("Project2", List.of(task2), 2L);

        when(projectService.findAll()).thenReturn(Optional.of(List.of(project1, project2)));
        when(taskRepository.findTasksGroupedByDeadline()).thenReturn(Optional.of(List.of(task1, task2, task3)));

        var result = taskService.findTasksGroupedByDeadline();

        assertTrue(result.isPresent());
        assertEquals(2, result.get().size());
        assertTrue(result.get().containsKey(LocalDate.of(2025, 8, 10)));
        assertTrue(result.get().containsKey(LocalDate.of(2025, 8, 15)));

        var tasksDeadline10 = result.get().get(LocalDate.of(2025, 8, 10));
        assertTrue(tasksDeadline10.containsKey("Project1"));
        assertTrue(tasksDeadline10.containsKey("Project2"));
        assertEquals(1, tasksDeadline10.get("Project1").size());
        assertEquals(1, tasksDeadline10.get("Project2").size());

        var tasksDeadline15 = result.get().get(LocalDate.of(2025, 8, 15));
        assertTrue(tasksDeadline15.containsKey("Project1"));
        assertEquals(1, tasksDeadline15.get("Project1").size());

        verify(projectService, times(1)).findAll();
        verify(taskRepository, times(1)).findTasksGroupedByDeadline();
    }

    @Test
    void testFindTasksGroupedByDeadline_ReturnsEmpty_WhenNoProjects() {
        when(taskRepository.findTasksGroupedByDeadline()).thenReturn(Optional.empty());

        var result = taskService.findTasksGroupedByDeadline();

        assertFalse(result.isPresent());
        verify(projectService, never()).findAll();
        verify(taskRepository, times(1)).findTasksGroupedByDeadline();
    }
}