package com.example.eventdrivenproject;

//import Add_A_Lecture.gridPaneConstructor;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.geometry.Insets;

import java.util.Arrays;


public class displaySchedule extends Application {
    private final Button[][] timetableButtons = new Button[9][6];
    private final String[][] timetableData = new String[9][6];
    GridPane currentGrid;


    @Override
    public void start(Stage primaryStage) {
        try {
            TabPane root = new TabPane();
            Tab displayTab = new Tab("Display Schedule");
            BorderPane display = new BorderPane();

            if(0 == 0) {
                gridPaneConstructor();
            } else {
                //currentGrid = menu.getCurrentGridPane();
            }

            display.setCenter(currentGrid);
            displayTab.setContent(display);
            root.getTabs().add(displayTab);
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Spring 2024/25 Class Timetable Display");
            primaryStage.show();
        } catch (Exception e) {
            System.out.println("Error: " + e);
            System.out.println("Error with starting the Display Schedule");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }



    private void editor(BorderPane editor){
        HBox rbuttons = new HBox();

        RadioButton r1 = new RadioButton("Red");
        RadioButton r2 = new RadioButton("Blue");
        RadioButton r3 = new RadioButton("Yellow");
        RadioButton r4 = new RadioButton("Green");
        RadioButton r5 = new RadioButton("Purple");
        ToggleGroup radioGroup = new ToggleGroup();
        r1.setToggleGroup(radioGroup);
        r2.setToggleGroup(radioGroup);
        r3.setToggleGroup(radioGroup);
        r4.setToggleGroup(radioGroup);
        r5.setToggleGroup(radioGroup);
        rbuttons.getChildren().add(r1);
        rbuttons.getChildren().add(r2);
        rbuttons.getChildren().add(r3);
        rbuttons.getChildren().add(r4);
        rbuttons.getChildren().add(r5);
        ComboBox<String> comboBox = new ComboBox<>();
        for(String moduleCode : moduleCodes){
            comboBox.getItems().add(moduleCode);
        }
        editor.setTop(comboBox);
        editor.setCenter(rbuttons);
        Button btnSave = getButton(comboBox, radioGroup);
        editor.setBottom(btnSave);
    }

    private Button getButton(ComboBox<String> comboBox, ToggleGroup radioGroup) {
        //GridPane grid = menu.getCurrentGridPane();
        Button btnSave = new Button("Save");
        btnSave.setOnAction(_ -> {
            System.out.println(btnSave.getText());
            if(comboBox.getValue()!= null&& radioGroup.getSelectedToggle()!= null){
                String moduleCode = comboBox.getValue();
                RadioButton r = (RadioButton) radioGroup.getSelectedToggle();
                String colour = r.getText();
                System.out.println(colour);
                for (int i = 0; i < timetableData.length; i++) {
                    for (int j = 1; j < timetableData[i].length; j++) {
                        if(timetableButtons[i][j] != null){
                            System.out.println(timetableButtons[i][j].getText());
                            if(timetableButtons[i][j].getText().contains(moduleCode)){
                                Button newButton = timetableButtons[i][j];
                                newButton.setBackground(new Background(new BackgroundFill(Color.web(colour), CornerRadii.EMPTY, Insets.EMPTY)));
                                //grid.add(newButton, i, j);
                            }
                        }
                    }
                }
            }else{
                //throw new IncorrectActionException(2);
            }
        });
        return btnSave;
    }

    @SuppressWarnings("DuplicatedCode")
    void gridPaneConstructor() {
        currentGrid = new GridPane();
        currentGrid.setGridLinesVisible(true);

        // spacing between columns/rows, padding
        currentGrid.setHgap(10);
        currentGrid.setVgap(5);
        currentGrid.setPadding(new Insets(10, 10, 10, 10));

        // enforce 6 equal columns
        ColumnConstraints columnConstraints = new ColumnConstraints();
        columnConstraints.setHgrow(Priority.ALWAYS);
        for (int i = 0; i < 6; i++) {
            currentGrid.getColumnConstraints().add(columnConstraints);
        }

        // weekday header
        String[] days = {"", " Monday", " Tuesday", " Wednesday", " Thursday", " Friday"};
        // add labels for each day to currentGrid; column i, row 0
        for (int i = 0; i < days.length; i++) {
            Label lblDay = new Label(days[i]);
            currentGrid.add(lblDay, i, 0);
        }

        // time labels from 9:00-18:00 (x10)
        String[] times = new String[9];
        for (int i = 0; i < times.length; i++) {
            // % starts format specifier, 02d pads integer with zero so minimum width must be at least 2 digits
            times[i] = String.format(" %02d:00", 9 + i);
        }

        // add said labels to first vertical column (row i + 1)
        for (int i = 0; i < times.length; i++) {
            Label lblTime = new Label(times[i]);
            currentGrid.add(lblTime, 0, i + 1);
        }

        // fill array with empty string
        for (String[] timetableArray : timetableData) {
            Arrays.fill(timetableArray, "");
        }
        //Days on right, Hours on left
        timetableData[0][1] = "bee";

        // create buttons for each cell in the timetable
        for (int i = 0; i < timetableData.length; i++) {
            for (int j = 1; j < timetableData[i].length; j++) {
                // make row and col immutable for the future lambda expression; action for button
                final int row = i;
                final int col = j;

                // button with timetable data, fill whole cell
                Button btnData = new Button(timetableData[i][j]);
                btnData.setMaxWidth(Double.MAX_VALUE);
                btnData.setMaxHeight(Double.MAX_VALUE);

                // button to open 'add lecture' dialogue box
                //scheduleALecture tmp =  new scheduleALecture();
                //btnData.setOnAction(_ -> tmp.lectureDialogue(btnData, row, col));

                // store the button reference to array
                timetableButtons[row][col] = btnData;

                // add at given position on timetable
                currentGrid.add(btnData, j, i + 1);
            }
        }
        //menu.setCurrentGridPane(currentGrid);
    }

    String[] moduleCodes = {
            "CS4115",
            "CS4076",
            "CS4815",
            "MA4413 ",
            "CS4006"
    };
}