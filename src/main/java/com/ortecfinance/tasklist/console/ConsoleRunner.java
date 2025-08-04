package com.ortecfinance.tasklist.console;

import com.ortecfinance.tasklist.console.config.ConsoleConfig;
import com.ortecfinance.tasklist.console.service.ConsoleTaskServiceImpl;
import com.ortecfinance.tasklist.dto.ProjectDTO;
import com.ortecfinance.tasklist.dto.TaskDTO;
import com.ortecfinance.tasklist.service.OperationService;
import com.ortecfinance.tasklist.service.ProjectService;
import com.ortecfinance.tasklist.service.TaskService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.TreeMap;

public class ConsoleRunner implements Runnable {

    private static final String QUIT = "quit";
    private static final String EMPTY_STRING = "";
    private static final String BLANK_STRING = " ";
    private static final String TASK_ID_MISSING = "Task ID required";
    private static final String INVALID_TASK_ID = "Task ID must be a number";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final BufferedReader in;
    private final PrintWriter out;
    private final TaskService taskService;
    private final ProjectService projectService;
    private final OperationService operationService;

    public ConsoleRunner(BufferedReader reader, PrintWriter writer, ConsoleTaskServiceImpl taskService, ProjectService projectService, OperationService operationService) {
        this.in = reader;
        this.out = writer;
        this.taskService = taskService;
        this.projectService = projectService;
        this.operationService = operationService;
    }

    public static void startConsole() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(ConsoleConfig.class)) {
            context.getBean(ConsoleRunner.class).run();
        }
    }

    @Override
    public void run() {
        printWelcome();
        while (true) {
            out.print("> ");
            out.flush();

            final var command = readInput();
            if (command.equals(QUIT)) {
                break;
            }
            processCommand(TaskCommand.parse(command));
        }
    }

    private void printWelcome() {
        out.println("Welcome to TaskList! Type 'help' for available commands.");
    }

    private String readInput() {
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read input", e);
        }
    }

    private void processCommand(TaskCommand cmd) {
        try {
            switch (cmd.command()) {
                case "show" -> showAllTasks();
                case "add" -> handleAdd(cmd.args());
                case "check" -> setChecked(cmd.args());
                case "uncheck" -> setUnChecked(cmd.args());
                case "help" -> showHelp();
                case "deadline" -> setDeadline(cmd.args());
                case "today" -> showTasksDueToday();
                case "view-by-deadline" -> showTasksByDeadline();
                default -> showError(cmd.command());
            }
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
        }
    }

    private void showAllTasks() {
        projectService.findAll().ifPresent(projectDTOS ->
                projectDTOS.forEach(this::printProject));
    }

    private void handleAdd(String[] args) {
        if (args.length < 2) {
            out.println("Invalid add command");
            return;
        }

        switch (args[0]) {
            case "project" -> projectService.save(args[1]);
            case "task" -> {
                if (args.length < 3) {
                    out.println("Invalid task command");
                    return;
                }
                taskService.save(args[1], String.join(BLANK_STRING, args[2]));
            }
            default -> out.println("Unknown add command: " + args[0]);
        }
    }

    private void printProject(final ProjectDTO projectDTO) {
        out.println(projectDTO.getName());
        projectDTO.getTasks().forEach(this::printTask);
        out.println();
    }

    private void printTask(final TaskDTO taskDTO) {
        out.printf("    [%c] %d: %s%s%n",
                (taskDTO.isChecked() ? 'x' : ' '),
                taskDTO.getId(),
                taskDTO.getDescription(),
                (taskDTO.getDeadline() != null ? BLANK_STRING + taskDTO.getDeadline() : EMPTY_STRING));
    }

    private void setChecked(String[] args) {
        if (args.length != 1) {
            out.println(TASK_ID_MISSING);
            return;
        }

        try {
            final var taskId = Long.parseLong(args[0]);
            taskService.check(taskId);
        } catch (NumberFormatException e) {
            out.println(INVALID_TASK_ID);
        }
    }

    private void setUnChecked(String[] args) {
        if (args.length != 1) {
            out.println(TASK_ID_MISSING);
            return;
        }

        try {
            final var taskId = Long.parseLong(args[0]);
            taskService.uncheck(taskId);
        } catch (NumberFormatException e) {
            out.println(INVALID_TASK_ID);
        }
    }

    private void showHelp() {
        out.println("Commands:");
        operationService.findAllHelpOptions()
                .forEach(cmd -> out.println("  " + cmd.getSyntax()));
        out.println();
    }

    private void setDeadline(String[] args) {
        if (args.length != 2) {
            out.println("Task ID and date required");
            return;
        }

        try {
            long taskId = Long.parseLong(args[0]);
            final var deadline = LocalDate.parse(args[1], DATE_FORMATTER);
            taskService.setDeadline(taskId, deadline);
        } catch (NumberFormatException e) {
            out.println(INVALID_TASK_ID);
        } catch (DateTimeParseException e) {
            out.println("Invalid date format. Use DD-MM-YYYY");
        }
    }

    private void showTasksDueToday() {
        taskService.findTasksDueToday()
                .ifPresentOrElse(
                        this::printTasksDueToday,
                        () -> out.println("No tasks due today")
                );

    }

    private void printTasksDueToday(TreeMap<LocalDate, TreeMap<String, List<TaskDTO>>> groupedTasks) {
        if (groupedTasks
                .isEmpty()) {
            out.println("No tasks due today");
            return;
        }

        groupedTasks.forEach((deadline, projectTasks) -> {
            projectTasks.forEach((projectName, tasks) -> {
                out.println(projectName);
                tasks.forEach(this::printTaskWithoutDeadline);
                out.println();
            });
        });
    }

    private void showTasksByDeadline() {
        taskService.findTasksGroupedByDeadline()
                .ifPresentOrElse(
                        this::printTasksByDeadline,
                        () -> out.println("No tasks found")
                );
    }

    private void printTasksByDeadline(TreeMap<LocalDate, TreeMap<String, List<TaskDTO>>> groupedTasks) {

        groupedTasks.forEach((deadline, projectTasks) -> {
            out.println(deadline.equals(LocalDate.MAX) ? "No deadline:" : deadline + ":");

            projectTasks.forEach((projectName, tasks) -> {
                out.printf("    %s:%n", projectName);
                tasks.forEach(task ->
                        out.printf("        [%c] %d: %s%n",
                                (task.isChecked() ? 'x' : ' '),
                                task.getId(),
                                task.getDescription())
                );
            });
            out.println();
        });

    }

    private void printTaskWithoutDeadline(final TaskDTO taskDTO) {
        out.printf("    [%c] %d: %s%n",
                (taskDTO.isChecked() ? 'x' : ' '),
                taskDTO.getId(),
                taskDTO.getDescription());
    }

    private void showError(String command) {
        out.printf("Unknown command \"%s\"%n", command);
    }


}
