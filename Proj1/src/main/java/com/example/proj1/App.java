package com.example.proj1;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class App extends Application {

    private Arraylist<Task> tasks;
    private int totalTime;
    private int[][] dpArr;
    private VBox taskListBox;
    private TextField timeField;
    private TextArea resultArea;
    private GridPane dpTableGrid;
    private File currentFile;
    private TabPane tabPane;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        tasks = new Arraylist<>(20); // initial capacity with 20

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        VBox topSection = header(primaryStage);
        root.setTop(topSection);

        tabPane = new TabPane();

        Tab taskTab = new Tab("Tasks");
        taskTab.setClosable(false);
        taskTab.setContent(createTaskListSection());

        Tab dpTableTab = new Tab("DP Table");
        dpTableTab.setClosable(false);
        dpTableTab.setContent(dpTable());

        Tab resultsTab = new Tab("Results");
        resultsTab.setClosable(false);
        resultsTab.setContent(getResults());

        tabPane.getTabs().addAll(taskTab, dpTableTab, resultsTab);

        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1000, 650);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox header(Stage stage) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        Label titleLabel = new Label("Task Scheduling System");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        HBox controlBox = new HBox(10);
        controlBox.setAlignment(Pos.CENTER_LEFT);

        Button loadButton = new Button("Load File");
        loadButton.setOnAction(e -> loadTasksFromFile(stage));

        Button saveButton = new Button("Save File");
        saveButton.setOnAction(e -> saveTasksToFile());

        Label timeLabel = new Label("Time:");
        timeField = new TextField("8");
        timeField.setPrefWidth(50);

        Button solveButton = new Button("Solve");
        solveButton.setOnAction(e -> solveProblem());

        Button compareButton = new Button("Compare");
        compareButton.setOnAction(e -> compareApproaches());

        controlBox.getChildren().addAll(loadButton, saveButton, new Separator(), timeLabel, timeField, solveButton,
                compareButton);

        vbox.getChildren().addAll(titleLabel, controlBox);
        return vbox;
    }

    private VBox createTaskListSection() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        taskListBox = new VBox(5);
        taskListBox.setPadding(new Insets(5));

        ScrollPane scrollPane = new ScrollPane(taskListBox);
        scrollPane.setFitToWidth(true);

        HBox addTaskBox = new HBox(10);
        addTaskBox.setAlignment(Pos.CENTER_LEFT);

        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        nameField.setPrefWidth(200);

        TextField taskTimeField = new TextField();
        taskTimeField.setPromptText("Hours");
        taskTimeField.setPrefWidth(60);

        TextField valueField = new TextField();
        valueField.setPromptText("Value");
        valueField.setPrefWidth(60);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> {
            addTask(nameField.getText(), taskTimeField.getText(), valueField.getText());
            nameField.clear();
            taskTimeField.clear();
            valueField.clear();
        });

        addTaskBox.getChildren().addAll(nameField, taskTimeField, valueField, addButton);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        vbox.getChildren().addAll(scrollPane, addTaskBox);
        return vbox;
    }

    private VBox dpTable() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        dpTableGrid = new GridPane();
        dpTableGrid.setHgap(1);
        dpTableGrid.setVgap(1);

        ScrollPane dpScrollPane = new ScrollPane(dpTableGrid);
        dpScrollPane.setFitToWidth(true);
        dpScrollPane.setFitToHeight(true);

        VBox.setVgrow(dpScrollPane, Priority.ALWAYS);
        vbox.getChildren().add(dpScrollPane);
        return vbox;
    }

    private VBox getResults() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setFont(Font.font("Monospaced", 12));

        VBox.setVgrow(resultArea, Priority.ALWAYS);
        vbox.getChildren().add(resultArea);
        return vbox;
    }

    private void loadTasksFromFile(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Tasks File");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            currentFile = file;
            getTasks(file);
            if (!tasks.isEmpty()) {

            }
        }
    }

    private void saveTasksToFile() {
        if (currentFile == null) {
            return;
        }

        if (tasks.isEmpty()) {
            return;
        }

        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(currentFile));

            int hours = Integer.parseInt(timeField.getText());
            writer.write(tasks.size() + "," + hours);
            writer.newLine();

            for (int i = 0; i < tasks.size(); i++) {
                Task task = tasks.get(i);
                writer.write(task.getName() + "," + task.getTimeRequired() + "," + task.getProductivityValue());
                writer.newLine();
            }
            writer.close();

        } catch (Exception e) {
        }
    }

    private void getTasks(File file) {
        try {
            FileReader fr = new FileReader(file);
            BufferedReader sc = new BufferedReader(fr);
            String line;

            tasks.clear();
            taskListBox.getChildren().clear();

            line = sc.readLine();
            if (line != null && line.contains(",")) {
                String[] firstLine = line.split(",");
                if (firstLine.length == 2) {
                    timeField.setText(firstLine[1].trim());
                    line = sc.readLine();
                }
            }

            while (line != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] tokens = line.split(",");
                    if (tokens.length == 3) {
                        String name = tokens[0].trim();
                        int hours = Integer.parseInt(tokens[1].trim());
                        int productivity = Integer.parseInt(tokens[2].trim());
                        Task task = new Task(name, hours, productivity);
                        tasks.add(task);
                        addTaskToUI(task, tasks.size() - 1);
                    }
                }
                line = sc.readLine();
            }
            sc.close();
        } catch (Exception e) {
        }
    }

    private void addTask(String name, String timeStr, String valueStr) {
        if (name.isEmpty() || timeStr.isEmpty() || valueStr.isEmpty()) {

            return;
        }

        try {
            int time = Integer.parseInt(timeStr);
            int value = Integer.parseInt(valueStr);
            Task task = new Task(name, time, value);
            tasks.add(task);
            addTaskToUI(task, tasks.size() - 1);
        } catch (NumberFormatException e) {
        }
    }

    private void addTaskToUI(Task task, int index) {
        HBox taskRow = new HBox(10);
        taskRow.setPadding(new Insets(5));
        taskRow.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(task.getName());
        nameLabel.setPrefWidth(200);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        Label timeLabel = new Label(task.getTimeRequired() + "h");
        timeLabel.setPrefWidth(50);

        Label valueLabel = new Label("V:" + task.getProductivityValue());
        valueLabel.setPrefWidth(60);

        Button removeButton = new Button("Delete");
        removeButton.setOnAction(e -> {
            tasks.remove(index);
            refreshTaskList();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        taskRow.getChildren().addAll(nameLabel, timeLabel, valueLabel, spacer, removeButton);
        taskListBox.getChildren().add(taskRow);
    }

    private void refreshTaskList() {
        taskListBox.getChildren().clear();
        for (int i = 0; i < tasks.size(); i++) {
            addTaskToUI(tasks.get(i), i);
        }
    }

    private void solveProblem() {
        if (tasks.isEmpty()) {
            return;
        }

        try {
            totalTime = Integer.parseInt(timeField.getText());
            dpArr = new int[tasks.size() + 1][totalTime + 1];

            KnapSackResult result = knapSack();
            displayResult(result.selectedTasks, result.totalProductivity, result.totalTimeUsed,
                    "Dynamic Programming Solution");
            displayDPTable(dpArr, totalTime);

            tabPane.getSelectionModel().select(2);

        } catch (NumberFormatException e) {
        }
    }

    private void compareApproaches() {
        if (tasks.isEmpty()) {
            return;
        }

        try {
            totalTime = Integer.parseInt(timeField.getText());
            dpArr = new int[tasks.size() + 1][totalTime + 1];

            KnapSackResult dpResult = knapSack();
            KnapSackResult greedyResult = greedy();

            StringBuilder sb = new StringBuilder();

            sb.append("DYNAMIC PROGRAMMING SOLUTION:\n");
            sb.append("───────────────────────────────────────────────────────────────\n");
            appendResultDetails(sb, dpResult.selectedTasks, dpResult.totalProductivity, dpResult.totalTimeUsed);

            sb.append("\n\nGREEDY SOLUTION:\n");
            sb.append("───────────────────────────────────────────────────────────────\n");
            appendResultDetails(sb, greedyResult.selectedTasks, greedyResult.totalProductivity,
                    greedyResult.totalTimeUsed);

            resultArea.setText(sb.toString());
            displayDPTable(dpArr, totalTime);

            tabPane.getSelectionModel().select(2);

        } catch (NumberFormatException e) {

        }
    }

    private KnapSackResult knapSack() {
        int n = tasks.size();
        int m = totalTime;

        for (int j = 0; j <= n; j++) {
            dpArr[j][0] = 0;
        }
        for (int i = 0; i <= m; i++) {
            dpArr[0][i] = 0;
        }

        for (int j = 1; j <= n; j++) {
            Task currentTask = tasks.get(j - 1);
            int time = currentTask.getTimeRequired();
            int value = currentTask.getProductivityValue();

            for (int i = 1; i <= m; i++) {
                if (time <= i) {
                    int withoutTask = dpArr[j - 1][i];
                    int withTask = value + dpArr[j - 1][i - time];
                    dpArr[j][i] = Math.max(withoutTask, withTask);
                } else {
                    dpArr[j][i] = dpArr[j - 1][i];
                }
            }
        }

        Arraylist<Task> selectedTasks = new Arraylist<>(n);
        int i = m;
        int j = n;
        int totalTimeUsed = 0;

        while (i > 0 && j > 0) {
            if (dpArr[j][i] != dpArr[j - 1][i]) {
                Task selectedTask = tasks.get(j - 1);
                selectedTasks.add(0, selectedTask);
                totalTimeUsed += selectedTask.getTimeRequired();
                i -= selectedTask.getTimeRequired();
            }
            j--;
        }

        int totalProductivity = dpArr[n][m];
        return new KnapSackResult(selectedTasks, totalProductivity, totalTimeUsed);
    }

    private KnapSackResult greedy() {
        Arraylist<TaskWithRatio> sortedTasks = new Arraylist<>(tasks.size());

        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            double ratio = (double) task.getProductivityValue() / task.getTimeRequired();
            sortedTasks.add(new TaskWithRatio(task, ratio));
        }

        for (int i = 0; i < sortedTasks.size() - 1; i++) {
            for (int j = 0; j < sortedTasks.size() - i - 1; j++) {
                if (sortedTasks.get(j).ratio < sortedTasks.get(j + 1).ratio) {
                    TaskWithRatio temp = sortedTasks.get(j);
                    sortedTasks.set(j, sortedTasks.get(j + 1));
                    sortedTasks.set(j + 1, temp);
                }
            }
        }

        Arraylist<Task> selected = new Arraylist<>(tasks.size());
        int timeUsed = 0;
        int productivity = 0;

        for (int i = 0; i < sortedTasks.size(); i++) {
            TaskWithRatio twr = sortedTasks.get(i);
            if (timeUsed + twr.task.getTimeRequired() <= totalTime) {
                selected.add(twr.task);
                timeUsed += twr.task.getTimeRequired();
                productivity += twr.task.getProductivityValue();
            }
        }

        return new KnapSackResult(selected, productivity, timeUsed);
    }

    private void displayResult(Arraylist<Task> selectedTasks, int totalProductivity, int totalTimeUsed, String title) {
        StringBuilder sb = new StringBuilder();
        appendResultDetails(sb, selectedTasks, totalProductivity, totalTimeUsed);
        resultArea.setText(sb.toString());
    }

    private void appendResultDetails(StringBuilder sb, Arraylist<Task> selectedTasks, int totalProductivity,
                                     int totalTimeUsed) {
        sb.append("Selected Tasks:\n");
        for (int i = 0; i < selectedTasks.size(); i++) {
            Task task = selectedTasks.get(i);
            sb.append(String.format("  • %-25s (Time: %2dh, Value: %3d)\n",
                    task.getName(), task.getTimeRequired(), task.getProductivityValue()));
        }
        sb.append("\n");
        sb.append(String.format("Total Time Used:      %d hours\n", totalTimeUsed));
        sb.append(String.format("Total Productivity:   %d\n", totalProductivity));
    }

    private void displayDPTable(int[][] dpTable, int totalTime) {
        dpTableGrid.getChildren().clear();

        int rows = dpTable.length;
        int cols = Math.min(dpTable[0].length, totalTime + 1);

        Label cornerLabel = new Label("Task\\Time");
        cornerLabel.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; " +
                "-fx-padding: 5; -fx-font-weight: bold;");
        cornerLabel.setMinWidth(120);
        dpTableGrid.add(cornerLabel, 0, 0);

        for (int j = 0; j < cols; j++) {
            Label colLabel = new Label(String.valueOf(j));
            colLabel.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; " +
                    "-fx-padding: 5; -fx-font-weight: bold; -fx-alignment: center;");
            colLabel.setMinWidth(45);
            dpTableGrid.add(colLabel, j + 1, 0);
        }

        for (int i = 0; i < rows; i++) {
            String rowName = (i == 0) ? "0" : tasks.get(i - 1).getName();
            Label rowLabel = new Label(rowName);
            rowLabel.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; " +
                    "-fx-padding: 5; -fx-font-weight: bold;");
            rowLabel.setMinWidth(120);
            dpTableGrid.add(rowLabel, 0, i + 1);

            for (int j = 0; j < cols; j++) {
                Label cellLabel = new Label(String.valueOf(dpTable[i][j]));
                String bgColor = "#f5f5f5";
                cellLabel.setStyle("-fx-background-color: " + bgColor + "; " +
                        "-fx-padding: 5; -fx-border-color: #e0e0e0; " +
                        "-fx-alignment: center;");
                cellLabel.setMinWidth(45);
                dpTableGrid.add(cellLabel, j + 1, i + 1);
            }
        }
    }

    private static class TaskWithRatio {
        Task task;
        double ratio;

        TaskWithRatio(Task task, double ratio) {
            this.task = task;
            this.ratio = ratio;
        }
    }

    private static class KnapSackResult {
        Arraylist<Task> selectedTasks;
        int totalProductivity;
        int totalTimeUsed;

        KnapSackResult(Arraylist<Task> selectedTasks, int totalProductivity, int totalTimeUsed) {
            this.selectedTasks = selectedTasks;
            this.totalProductivity = totalProductivity;
            this.totalTimeUsed = totalTimeUsed;
        }
    }
}
