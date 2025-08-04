package com.ortecfinance.tasklist.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class OperationInfoDTO implements Serializable {

    private final String operation;
    private final String description;
    private final String syntax;

}
