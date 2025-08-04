package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectServiceImpl projectService;

    @Test
    void testFindByName_WhenProjectExists_ShouldReturnProjectDTO() {
        final var projectName = "Test Project";
        final var expectedProjectDTO = new ProjectDTO();
        expectedProjectDTO.setName(projectName);

        when(projectRepository.findByName(projectName)).thenReturn(expectedProjectDTO);

        final var result = projectService.findByName(projectName);

        assertNotNull(result);
        assertEquals(expectedProjectDTO, result);
        verify(projectRepository, times(1)).findByName(projectName);
    }

    @Test
    void testFindByName_WhenProjectDoesNotExist_ShouldReturnNull() {
        final var projectName = "Non-existent Project";
        when(projectRepository.findByName(projectName)).thenReturn(null);

        final var result = projectService.findByName(projectName);

        assertEquals(null, result);
        verify(projectRepository, times(1)).findByName(projectName);
    }

    @Test
    void testFindAll_WhenProjectsExist_ShouldReturnProjectList() {
        final var firstProjectDTO = new ProjectDTO();
        firstProjectDTO.setName("Project 1");
        final var secondProjectDTO = new ProjectDTO();
        secondProjectDTO.setName("Project 2");

        final var projectDTOS = List.of(firstProjectDTO, secondProjectDTO);
        when(projectRepository.findAll()).thenReturn(Optional.of(projectDTOS));

        final var result = projectService.findAll();

        assertNotNull(result);
        assertEquals(projectDTOS, result.orElseThrow());
        verify(projectRepository, times(1)).findAll();
    }

    @Test
    void testFindAll_WhenNoProjectsExist_ShouldReturnEmptyOptional() {
        when(projectRepository.findAll()).thenReturn(Optional.empty());

        final var result = projectService.findAll();

        assertNotNull(result);
        assertEquals(Optional.empty(), result);
        verify(projectRepository, times(1)).findAll();
    }

    @Test
    void testSave_ShouldCallRepositorySave() {
        final var projectName = "New Project";

        projectService.save(projectName);

        verify(projectRepository, times(1)).save(projectName);
    }

}