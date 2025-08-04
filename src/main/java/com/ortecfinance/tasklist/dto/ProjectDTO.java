package com.ortecfinance.tasklist.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDTO {

    @NotEmpty
    private String name;
    private List<TaskDTO> tasks = new ArrayList<>();
    private long id;

}
