package com.ortecfinance.tasklist.factory;

import com.ortecfinance.tasklist.console.ConsoleRunner;

public class ConsoleTaskProcessor implements TaskProcessor {

    @Override
    public void process() {
        System.out.println("Starting console Application");
        ConsoleRunner.startConsole();
    }

}
