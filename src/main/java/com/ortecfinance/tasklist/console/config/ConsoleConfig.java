package com.ortecfinance.tasklist.console.config;

import com.ortecfinance.tasklist.console.ConsoleRunner;
import com.ortecfinance.tasklist.console.service.ConsoleTaskServiceImpl;
import com.ortecfinance.tasklist.service.OperationService;
import com.ortecfinance.tasklist.service.ProjectService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;

@Configuration
@ComponentScan("com.ortecfinance.tasklist")
public class ConsoleConfig {

    @Bean
    public BufferedReader bufferedReader() {
        return new BufferedReader(new InputStreamReader(System.in));
    }

    @Bean
    public PrintWriter printWriter() {
        return new PrintWriter(System.out, true);
    }

    @Bean
    public ConsoleRunner consoleRunner(BufferedReader bufferedReader, PrintWriter printWriter,
                                       ConsoleTaskServiceImpl taskService, ProjectService projectService,
                                       OperationService operationService) {
        return new ConsoleRunner(bufferedReader, printWriter, taskService, projectService, operationService);
    }

}
