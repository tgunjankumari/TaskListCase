package com.ortecfinance.tasklist.console;

public record TaskCommand(String command, String[] args) {
    public static TaskCommand parse(String input) {
        String[] parts = input.split(" ", 2);
        String command = parts[0];
        String[] args = parts.length > 1 ? parts[1].split(" ") : new String[0];
        return new TaskCommand(command, args);
    }
}
