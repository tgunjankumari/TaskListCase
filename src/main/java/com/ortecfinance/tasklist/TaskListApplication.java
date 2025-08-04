package com.ortecfinance.tasklist;

import com.ortecfinance.tasklist.factory.TaskListFactory;
import com.ortecfinance.tasklist.factory.TaskProcessor;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TaskListApplication {

    public static void main(String[] args) {
        TaskProcessor processor = new TaskListFactory().getTaskProcessor(args);
        processor.process();
    }

}
