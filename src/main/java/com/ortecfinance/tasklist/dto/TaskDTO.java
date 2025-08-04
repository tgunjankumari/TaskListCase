package com.ortecfinance.tasklist.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO implements Serializable {
    private long id;
    @NotEmpty
    private String description;
    private LocalDate deadline;
    private boolean checked = false;
    private long projectId;
}
