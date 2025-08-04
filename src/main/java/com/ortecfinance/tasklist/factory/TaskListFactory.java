package com.ortecfinance.tasklist.factory;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class TaskListFactory {

    public TaskProcessor getTaskProcessor(String[] args) {
        return (args.length == 0) ? new ConsoleTaskProcessor() : new WebTaskProcessor(args);
    }

}
