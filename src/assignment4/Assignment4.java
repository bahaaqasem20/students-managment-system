/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMain.java to edit this template
 */
package assignment4;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 *
 * @author BahaaEldeen Mahmoud Qasem 120210574
 */
public class Assignment4 extends Application {

    private TableView<Students> tableView = new TableView<>();
    private ObservableList<Students> studentList = FXCollections.observableArrayList();
    private Button addButton, editButton, deleteButton, registerButton, refreshButton;
    Label sqlQueryLabel;

    @Override
    public void start(Stage primaryStage) {
        DatabaseHelper.initializeDatabase();

        VBox mainVbox = new VBox(10);
        mainVbox.setPadding(new Insets(10));

        TableColumn<Students, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Students, Integer> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Students, Integer> majorColumn = new TableColumn<>("Major");
        majorColumn.setCellValueFactory(new PropertyValueFactory<>("major"));

        TableColumn<Students, Integer> gradeColumn = new TableColumn<>("Grade");
        gradeColumn.setCellValueFactory(new PropertyValueFactory<>("grade"));

        tableView.getColumns().addAll(idColumn, nameColumn, majorColumn, gradeColumn);
        tableView.setItems(studentList);

        addButton = new Button("Add Student");
        editButton = new Button("Edit Student");
        deleteButton = new Button("Delete Student");
        registerButton = new Button("Register Course");
        refreshButton = new Button("Refresh");

        HBox buttonBox = new HBox(10, addButton, editButton, deleteButton, registerButton, refreshButton);

        sqlQueryLabel = new Label("Sql Query: ");
        TextArea queryArea = new TextArea();
        queryArea.setPromptText("Enter your SQL query... ");
        queryArea.setPrefRowCount(3);

        Button executeQueryButton = new Button("Execute");
        TableView<ObservableList<String>> queryResultTable = new TableView<>();

        VBox queryBox = new VBox(10, sqlQueryLabel, queryArea, executeQueryButton, queryResultTable);

        mainVbox.getChildren().addAll(tableView, buttonBox, queryBox);

        addButton.setOnAction(e -> showAddStudentDialog());
        editButton.setOnAction(e -> showEditStudentDialog());
        deleteButton.setOnAction(e -> deleteSelectedStudent());
        refreshButton.setOnAction(e -> showRegisterCourseDialog());
        refreshButton.setOnAction(e -> refreshTable());
        executeQueryButton.setOnAction(e -> executeCustomQuery(queryArea.getText(), queryResultTable));

        refreshTable();

        Scene scene = new Scene(mainVbox, 800, 600);
        primaryStage.setTitle("Student Database Management System");
        primaryStage.setScene(scene);
        primaryStage.show();

    }

    private void refreshTable() {
        studentList.clear();
        studentList.addAll(StudentHandler.getAllStudents());
    }

    private void showAddStudentDialog() {
        Dialog<Students> dialog = new Dialog<>();
        dialog.setTitle("Add New Student");
        dialog.setHeaderText("Enter student details: ");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField idField = new TextField();
        TextField nameField = new TextField();
        TextField majorField = new TextField();
        TextField gradeField = new TextField();
        
        grid.add(new Label("ID:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Name:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Major:"), 0, 2);
        grid.add(majorField, 1, 2);
        grid.add(new Label("Grade:"), 0, 3);
        grid.add(gradeField, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        
        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    Students students = new Students();
                    students.setId(Integer.parseInt(idField.getText()));
                    students.setName(nameField.getText());
                    students.setMajor(majorField.getText());
                    students.setGrade(Double.parseDouble(gradeField.getText()));
                    return students;
                } catch (NumberFormatException e) {
                    showAlert("Invalid input", "Please enter valid numeric values for ID and Grade.");
                    return null;
                }
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(student -> {
            if (StudentHandler.addStudent(student)) {
                refreshTable();
                showAlert("Success", "Student added successfully.");
            } else {
                showAlert("Error", "Failed to add student.");
            }
        });
    }
    
    private void showEditStudentDialog() {
        Students selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a student to edit.");
            return;
        }
        
        Dialog<Students> dialog = new Dialog<>();
        dialog.setTitle("Edit Student");
        dialog.setHeaderText("Edit student details:");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField idField = new TextField(String.valueOf(selected.getId()));
        idField.setDisable(true); 
        TextField nameField = new TextField(selected.getName());
        TextField majorField = new TextField(selected.getMajor());
        TextField gradeField = new TextField(String.valueOf(selected.getGrade()));
        
        grid.add(new Label("ID:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Name:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Major:"), 0, 2);
        grid.add(majorField, 1, 2);
        grid.add(new Label("Grade:"), 0, 3);
        grid.add(gradeField, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Students students = new Students();
                    students.setId(Integer.parseInt(idField.getText()));
                    students.setName(nameField.getText());
                    students.setMajor(majorField.getText());
                    students.setGrade(Double.parseDouble(gradeField.getText()));
                    return students;
                } catch (NumberFormatException e) {
                    showAlert("Invalid input", "Please enter valid numeric values for Grade.");
                    return null;
                }
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(student -> {
            if (StudentHandler.updateStudent(student)) {
                refreshTable();
                showAlert("Success", "Student updated successfully.");
            } else {
                showAlert("Error", "Failed to update student.");
            }
        });
    }
    
    private void deleteSelectedStudent() {
        Students selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a student to delete.");
            return;
        }
        
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Deletion");
        confirmation.setHeaderText("Delete Student");
        confirmation.setContentText("Are you sure you want to delete " + selected.getName() + "?");
        
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (StudentHandler.deleteStudent(selected.getId())) {
                    refreshTable();
                    showAlert("Success", "Student deleted successfully.");
                } else {
                    showAlert("Error", "Failed to delete student.");
                }
            }
        });
    }
    
    private void showRegisterCourseDialog() {
        Students selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a student to register for a course.");
            return;
        }
        
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Register Course");
        dialog.setHeaderText("Register student for a course:");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField studentIdField = new TextField(String.valueOf(selected.getId()));
        studentIdField.setDisable(true);
        TextField courseIdField = new TextField();
        
        grid.add(new Label("Student ID:"), 0, 0);
        grid.add(studentIdField, 1, 0);
        grid.add(new Label("Course ID:"), 0, 1);
        grid.add(courseIdField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        
        ButtonType registerButtonType = new ButtonType("Register", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(registerButtonType, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == registerButtonType) {
                try {
                    return Integer.parseInt(courseIdField.getText());
                } catch (NumberFormatException e) {
                    showAlert("Invalid input", "Please enter a valid numeric value for Course ID.");
                    return null;
                }
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(courseId -> {
            if (StudentHandler.registerCourse(selected.getId(), courseId)) {
                showAlert("Success", "Student registered for course successfully.");
            } else {
                showAlert("Error", "Failed to register student for course.");
            }
        });
    }
    
    private void executeCustomQuery(String query, TableView<ObservableList<String>> resultTable) {
        if (query == null || query.trim().isEmpty()) {
            showAlert("Empty Query", "Please enter a SQL query.");
            return;
        }
        
        try {
            ResultSet rs = StudentHandler.executeQuery(query);
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            // Clear previous results
            resultTable.getColumns().clear();
            resultTable.getItems().clear();
            
            // Create columns
            for (int i = 1; i <= columnCount; i++) {
                final int j = i - 1;
                TableColumn<ObservableList<String>, String> column = new TableColumn<>(metaData.getColumnName(i));
                column.setCellValueFactory(param -> new javafx.beans.property.SimpleStringProperty(param.getValue().get(j)));
                resultTable.getColumns().add(column);
            }
            
            // Populate data
            ObservableList<ObservableList<String>> data = FXCollections.observableArrayList();
            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= columnCount; i++) {
                    row.add(rs.getString(i));
                }
                data.add(row);
            }
            
            resultTable.setItems(data);
            
        } catch (Exception exception) {
            showAlert("Query Error", "Error executing: " + exception.getMessage());
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);

    }

}
