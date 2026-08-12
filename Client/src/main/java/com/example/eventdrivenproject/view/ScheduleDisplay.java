package com.example.eventdrivenproject.view;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.List;

public class ScheduleDisplay extends Application {
    private List<List<String>> timetable;
    private final Button[][] timetableButtons = new Button[9][6];
    private final String[][] timetableData = new String[9][6];
    GridPane currentGrid;

    @Override
    public void start(Stage primaryStage) {
        BorderPane display = new BorderPane();

        gridPaneConstructor();

        display.setCenter(currentGrid);
        Scene scene = new Scene(display);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Spring 2024/25 Class Timetable Display");
        primaryStage.show();
    }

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


        for (int i = 0; i < timetableData.length; i++) {
            for (int j = 1; j < timetableData[i].length; j++) {
                // make row and col immutable for the future lambda expression; action for button
                final int row = i;
                final int col = j;

                // button with timetable data, fill whole cell
                Button btnData = new Button(timetableData[i][j]);
                btnData.setMaxWidth(Double.MAX_VALUE);
                btnData.setMaxHeight(Double.MAX_VALUE);

                // store the button reference to array
                timetableButtons[row][col] = btnData;

                // add at given position on timetable
                currentGrid.add(btnData, j, i + 1);
            }
        }
    }


    //Fills up the TimetableArray, first with empty strings, then with the info requested from the server
    public void timetable(List<List<String>> timetableFiller){
        // fill array with empty string
        for (String[] timetableArray : timetableData) {
            Arrays.fill(timetableArray, "");
        }

        for(int i = 0; i<timetableFiller.size(); i++){
            int hourPos = Integer.parseInt(timetableFiller.get(i).get(0));
            int dayPos = Integer.parseInt(timetableFiller.get(i).get(1));
            String info = timetableFiller.get(i).get(2)+"\n"+timetableFiller.get(i).get(3);
            timetableData[hourPos][dayPos] = info;

        }

        Stage stage = new Stage();
        start(stage);
    }
}