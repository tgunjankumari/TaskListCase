package com.ortecfinance.tasklist.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class TaskDTO implements Serializable {
    private long id;
    private String description;
    private LocalDate deadline;
    private boolean checked;
    private long projectId;
}
