package com.ortecfinance.tasklist.service;

import com.ortecfinance.tasklist.dto.OperationInfoDTO;

import java.util.List;

public interface OperationService {

    List<OperationInfoDTO> findAllHelpOptions();
}
