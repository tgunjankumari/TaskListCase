package com.ortecfinance.tasklist.console;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

import static java.time.format.DateTimeFormatter.ofPattern;

public final class TaskList implements Runnable {
    private static final String QUIT = "quit";

    private final Map<String, List<Task>> tasks = new LinkedHashMap<>();
    private final BufferedReader in;
    private final PrintWriter out;

    private long lastId = 0;

    public TaskList(BufferedReader reader, PrintWriter writer) {
        this.in = reader;
        this.out = writer;
    }

    public static void startConsole() {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        new TaskList(in, out).run();
    }

    public void run() {
        out.println("Welcome to TaskList! Type 'help' for available commands.");
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            execute(command);
        }
    }

    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "show":
                show();
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                check(commandRest[1]);
                break;
            case "uncheck":
                uncheck(commandRest[1]);
                break;
            case "help":
                help();
                break;
            case "deadline":
                setDeadline(commandRest[1]);
                break;
            case "today":
                showTasksDueToday();
                break;
            case "view-by-deadline":
                showTasksByDeadline();
                break;
            default:
                error(command);
                break;
        }
    }

    private void showTasksByDeadline() {
        final var projectsAndTasksByDeadline = tasks.entrySet().stream()
                .flatMap(entry -> entry.getValue().stream()
                        .map(task -> new AbstractMap.SimpleEntry<>(entry.getKey(), task)))
                .collect(Collectors.partitioningBy(entry -> entry.getValue().getDeadline() != null));

        projectsAndTasksByDeadline.get(true).stream()
                .collect(Collectors.groupingBy(
                        entry -> entry.getValue().getDeadline(),
                        TreeMap::new,
                        Collectors.groupingBy(
                                AbstractMap.SimpleEntry::getKey,
                                TreeMap::new,
                                Collectors.mapping(
                                        AbstractMap.SimpleEntry::getValue,
                                        Collectors.toList()))))
                .forEach((date, projectTasks) -> {
                    out.printf("%s:%n", date);
                    projectTasks.forEach((project, allTask) -> {
                        out.printf("    %s:%n", project);
                        allTask.forEach(task ->
                                out.printf("        %d: %s%n",
                                        task.getId(),
                                        task.getDescription()));
                    });
                });

        final var noDeadlineTasks = projectsAndTasksByDeadline.get(false);
        if (!noDeadlineTasks.isEmpty()) {
            out.println("No deadline:");
            noDeadlineTasks.stream()
                    .collect(Collectors.groupingBy(
                            AbstractMap.SimpleEntry::getKey,
                            TreeMap::new,
                            Collectors.mapping(
                                    AbstractMap.SimpleEntry::getValue,
                                    Collectors.toList())))
                    .forEach((project, allTasks) -> {
                        out.printf("    %s:%n", project);
                        allTasks.forEach(task ->
                                out.printf("        %d: %s%n",
                                        task.getId(),
                                        task.getDescription()));
                    });
        }

    }

    private void showTasksDueToday() {
        final var today = LocalDate.now();
        tasks.entrySet().stream()
                .filter(project -> hasTasksDueToday(project.getValue(), today))
                .forEach(project -> printProjectDueToday(project, today));
    }

    private boolean hasTasksDueToday(List<Task> tasks, LocalDate today) {
        return tasks.stream()
                .anyMatch(task -> isTaskDueToday(task, today));
    }

    private boolean isTaskDueToday(Task task, LocalDate today) {
        return task.getDeadline() != null && today.isEqual(task.getDeadline());
    }

    private void printProjectDueToday(Map.Entry<String, List<Task>> project, LocalDate today) {
        out.println(project.getKey());
        project.getValue().stream()
                .filter(task -> isTaskDueToday(task, today))
                .forEach(this::printTaskWithoutDueDate);
        out.println();
    }

    private void printTaskWithoutDueDate(Task task) {
        out.printf("    [%c] %d: %s%n",
                (task.isDone() ? 'x' : ' '),
                task.getId(),
                task.getDescription());
    }

    private void setDeadline(String commandLine) {
        final var commands = commandLine.split(" ", 2);
        if (commands.length != 2) {
            out.println("Deadline command requires task ID and date in format YYYY-MM-DD");
        }

        try {
            final var taskId = Long.parseLong(commands[0]);
            final var dateFormatter = ofPattern("yyyy-MM-dd");
            final var deadLine = LocalDate.parse(commands[1], dateFormatter);

            if (tasks.isEmpty()) {
                out.println("No projects/tasks found");
            } else {
                updateTaskWithDeadLine(taskId, deadLine);
            }
        } catch (NumberFormatException e) {
            out.println("Task ID must be a number");
        } catch (DateTimeParseException e) {
            out.println("Invalid deadline format. Deadline must be in format YYYY-MM-DD");
        } catch (Exception e) {
            out.println("Unknown error occurred");
        }
    }

    public void updateTaskWithDeadLine(long taskId, LocalDate deadLine) {
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            for (Task task : project.getValue()) {
                if (task.getId() == taskId) {
                    task.setDeadline(deadLine);
                    return;
                }
            }
        }
        out.println("Could not find a task with an ID " + taskId);
    }

    private void show() {
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            out.println(project.getKey());
            for (Task task : project.getValue()) {
                out.printf("    [%c] %d: %s%s%n", (task.isDone() ? 'x' : ' '), task.getId(), task.getDescription(),
                        (task.getDeadline() != null ? " " + task.getDeadline() : ""));
            }
            out.println();
        }
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            addProject(subcommandRest[1]);
        } else if (subcommand.equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 2);
            addTask(projectTask[0], projectTask[1]);
        }
    }

    private void addProject(String name) {
        tasks.put(name, new ArrayList<Task>());
    }

    private void addTask(String project, String description) {
        List<Task> projectTasks = tasks.get(project);
        if (projectTasks == null) {
            out.printf("Could not find a project with the name \"%s\".", project);
            out.println();
            return;
        }
        projectTasks.add(new Task(nextId(), description, false));
    }

    private void check(String idString) {
        setDone(idString, true);
    }

    private void uncheck(String idString) {
        setDone(idString, false);
    }

    private void setDone(String idString, boolean done) {
        int id = Integer.parseInt(idString);
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            for (Task task : project.getValue()) {
                if (task.getId() == id) {
                    task.setDone(done);
                    return;
                }
            }
        }
        out.printf("Could not find a task with an ID of %d.", id);
        out.println();
    }

    private void help() {
        out.println("Commands:");
        out.println("  show");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <DD-MM-YYYY>");
        out.println("  today");
        out.println("  view-by-deadline");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }

    private long nextId() {
        return ++lastId;
    }
}
