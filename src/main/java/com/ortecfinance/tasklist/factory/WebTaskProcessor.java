package com.ortecfinance.tasklist.factory;

import com.ortecfinance.tasklist.TaskListApplication;
import org.springframework.boot.SpringApplication;

public class WebTaskProcessor implements TaskProcessor {

    private final String[] args;

    public WebTaskProcessor(String[] args) {
        this.args = args;
    }

    @Override
    public void process() {
        SpringApplication.run(TaskListApplication.class, args);
        System.out.println("localhost:8080/projects");
    }

}
