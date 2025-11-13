
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TimetableGUI extends Application {
    
    private TextField txtCourse, txtFaculty, txtRoom, txtSection;
    private DatePicker datePicker;
    private Spinner<Integer> spinStartHr, spinStartMin, spinEndHr, spinEndMin;
    private ListView<Activity> listView;
    
    @Override
    public void start(Stage stage) {
        // Initialize database
        DBConnection.initDB();
        
        stage.setTitle("Activity-Based Timetable Management - VIGNESH T - 2117240020406");
        
        // Input Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(20));
        
        // Input fields
        txtCourse = new TextField();
        txtCourse.setPromptText("e.g., Data Structures");
        
        txtFaculty = new TextField();
        txtFaculty.setPromptText("e.g., Dr. Smith");
        
        txtRoom = new TextField();
        txtRoom.setPromptText("e.g., Room 201");
        
        txtSection = new TextField();
        txtSection.setPromptText("e.g., A");
        
        datePicker = new DatePicker(LocalDate.now());
        
        // Time spinners
        spinStartHr = new Spinner<>(8, 20, 9);
        spinStartMin = new Spinner<>(0, 55, 0, 5);
        spinEndHr = new Spinner<>(8, 20, 10);
        spinEndMin = new Spinner<>(0, 55, 0, 5);
        
        spinStartHr.setEditable(true);
        spinStartMin.setEditable(true);
        spinEndHr.setEditable(true);
        spinEndMin.setEditable(true);
        
        // Add to form
        form.add(new Label("Course Name:"), 0, 0);
        form.add(txtCourse, 1, 0);
        
        form.add(new Label("Faculty:"), 0, 1);
        form.add(txtFaculty, 1, 1);
        
        form.add(new Label("Room:"), 0, 2);
        form.add(txtRoom, 1, 2);
        
        form.add(new Label("Section:"), 0, 3);
        form.add(txtSection, 1, 3);
        
        form.add(new Label("Date:"), 0, 4);
        form.add(datePicker, 1, 4);
        
        HBox startTimeBox = new HBox(5, new Label("Start Time:"), 
            spinStartHr, new Label(":"), spinStartMin);
        form.add(startTimeBox, 1, 5);
        
        HBox endTimeBox = new HBox(5, new Label("End Time:"), 
            spinEndHr, new Label(":"), spinEndMin);
        form.add(endTimeBox, 1, 6);
        
        // Buttons
        Button btnAdd = new Button("Add Activity");
        btnAdd.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        
        Button btnDelete = new Button("Delete Selected");
        btnDelete.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        
        Button btnRefresh = new Button("Refresh List");
        btnRefresh.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        
        HBox btnBox = new HBox(10, btnAdd, btnDelete, btnRefresh);
        btnBox.setPadding(new Insets(10));
        
        // ListView for activities
        listView = new ListView<>();
        listView.setPrefHeight(400);
        refreshList();
        
        // Button Actions
        btnAdd.setOnAction(e -> addActivity());
        btnDelete.setOnAction(e -> deleteActivity());
        btnRefresh.setOnAction(e -> refreshList());
        
        // Layout
        VBox leftPanel = new VBox(10, form, btnBox);
        leftPanel.setPadding(new Insets(10));
        
        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(10));
        Label lblActivities = new Label("Scheduled Activities:");
        lblActivities.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        rightPanel.getChildren().addAll(lblActivities, listView);
        
        HBox mainLayout = new HBox(20, leftPanel, rightPanel);
        mainLayout.setPadding(new Insets(10));
        
        Scene scene = new Scene(mainLayout, 950, 500);
        stage.setScene(scene);
        stage.show();
    }
    
    // Add new activity
    private void addActivity() {
        try {
            String course = txtCourse.getText().trim();
            String faculty = txtFaculty.getText().trim();
            String room = txtRoom.getText().trim();
            String section = txtSection.getText().trim();
            
            if (course.isEmpty() || faculty.isEmpty()) {
                showAlert("Validation Error", "Course and Faculty fields are required!");
                return;
            }
            
            LocalTime start = LocalTime.of(spinStartHr.getValue(), spinStartMin.getValue());
            LocalTime end = LocalTime.of(spinEndHr.getValue(), spinEndMin.getValue());
            
            if (!end.isAfter(start)) {
                showAlert("Time Error", "End time must be after start time!");
                return;
            }
            
            Activity newActivity = new Activity(course, faculty, room, 
                datePicker.getValue(), start, end, section);
            
            // Check for conflicts
            List<Activity> allActivities = DBConnection.getAllActivities();
            for (Activity existing : allActivities) {
                if (newActivity.hasConflict(existing)) {
                    if (newActivity.getFaculty().equalsIgnoreCase(existing.getFaculty())) {
                        showAlert("Faculty Conflict!", 
                            "Faculty " + faculty + " is already scheduled at this time:\n" + existing);
                        return;
                    }
                    if (newActivity.getRoom().equalsIgnoreCase(existing.getRoom())) {
                        showAlert("Room Conflict!", 
                            "Room " + room + " is already booked at this time:\n" + existing);
                        return;
                    }
                }
            }
            
            // Save to database
            if (DBConnection.saveActivity(newActivity)) {
                showAlert("Success", "Activity added successfully!");
                clearForm();
                refreshList();
            } else {
                showAlert("Error", "Failed to save activity to database.");
            }
            
        } catch (Exception ex) {
            showAlert("Error", "An error occurred: " + ex.getMessage());
        }
    }
    
    // Delete selected activity
    private void deleteActivity() {
        Activity selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select an activity to delete.");
            return;
        }
        
        if (DBConnection.deleteActivity(selected.getId())) {
            showAlert("Success", "Activity deleted successfully!");
            refreshList();
        } else {
            showAlert("Error", "Failed to delete activity.");
        }
    }
    
    // Refresh the activity list
    private void refreshList() {
        List<Activity> activities = DBConnection.getAllActivities();
        listView.setItems(FXCollections.observableArrayList(activities));
    }
    
    // Clear input form
    private void clearForm() {
        txtCourse.clear();
        txtFaculty.clear();
        txtRoom.clear();
        txtSection.clear();
        datePicker.setValue(LocalDate.now());
        spinStartHr.getValueFactory().setValue(9);
        spinStartMin.getValueFactory().setValue(0);
        spinEndHr.getValueFactory().setValue(10);
        spinEndMin.getValueFactory().setValue(0);
    }
    
    // Show alert dialog
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}

// VIGNESH T
// 2117240020406
