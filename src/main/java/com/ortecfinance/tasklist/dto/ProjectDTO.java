package com.ortecfinance.tasklist.dto;

import lombok.Data;

import java.util.List;

@Data
public class ProjectDTO {

    private String name;
    private List<TaskDTO> tasks;
    private long id;

}
