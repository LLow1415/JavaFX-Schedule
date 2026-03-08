package com.example.eventdrivenproject.view;

import javafx.scene.control.Alert;

public class Warning {
    public void incorrectAction(String message){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Action Not Found");
        alert.setHeaderText("Incorrect Action Exception");
        alert.setContentText("Invalid Request: "+message);
        alert.show();

    }
}
