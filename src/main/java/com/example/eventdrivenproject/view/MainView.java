package com.example.eventdrivenproject.view;

import com.example.eventdrivenproject.controller.MainController;
import com.example.eventdrivenproject.model.MainModel;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class MainView extends Application {
    private boolean mainView = true;
    @Override
    public void start(Stage stage) throws IOException {
        MainModel model = new MainModel();
        MainController controller = new MainController(model, this);

        //Port Stuff
        TextField address = new TextField();
        TextField port = new TextField();
        address.setPromptText("Address");
        port.setPromptText("Port");
        Button connect = new Button("CONNECT");
        HBox connectionView = new HBox();
        connectionView.setAlignment(Pos.CENTER);
        connectionView.getChildren().addAll(address,port,connect);


        VBox outputBox = new VBox();
        HBox buttonBox = new HBox();
        outputBox.getChildren().add(connectionView);

        String actions[] = {"Add", "Remove", "Display", "Other"};
        ComboBox action = new ComboBox(FXCollections.observableArrayList(actions));
        TilePane actionBG = new TilePane(action);

        String days[] = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        ComboBox date = new ComboBox(FXCollections.observableArrayList(days));

        String times[] = {"09:00-10:00", "10:00-11:00", "11:00-12:00", "12:00-13:00", "13:00-14:00", "14:00-15:00", "15:00-16:00", "16:00-17:00", "17:00-18:00"};
        ComboBox timeSlot = new ComboBox(FXCollections.observableArrayList(times));
        TextField room = new TextField();
        room.setPromptText("Enter Room No. Here");
        TextField module = new TextField();
        module.setPromptText("Enter Module Code Here");

        TextArea log = new TextArea();
        log.setEditable(false);

        Button send = new Button("Send Request");
        Button stop = new Button("Stop");
        Button clear = new Button("Clear");

        //Adds main interface features to output box
        outputBox.getChildren().add(actionBG);
        outputBox.getChildren().add(date);
        outputBox.getChildren().add(timeSlot);
        outputBox.getChildren().add(room);
        outputBox.getChildren().add(module);
        outputBox.getChildren().add(log);

        //Adds buttons to box, Then to the main output box
        buttonBox.getChildren().add(send);
        buttonBox.getChildren().add(stop);
        buttonBox.getChildren().add(clear);
        buttonBox.setAlignment(Pos.CENTER);
        outputBox.getChildren().add(buttonBox);

        Scene scene = new Scene(outputBox, 500, 500);
        stage.setScene(scene);
        stage.show();

        EventHandler<ActionEvent> sendEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                String choice = action.getValue().toString();
                //Doesn't work if not all is filled in, to be fixed
                String actions = "";
                String response = "";
                if(choice.equals("Add")){
                    try{
                        actions += "|" + date.getValue().toString() + "|" + timeSlot.getValue().toString() + "|" + room.getText() + "|" + module.getText();
                        response = controller.send(choice+actions);
                    } catch (Exception ex) {
                        System.out.println(ex);
                    }
                }
                else if(choice.equals("Remove")){
                    try{
                        actions += "|" + date.getValue().toString() + "|" + timeSlot.getValue().toString() + "|" + room.getText();
                        response = controller.send(choice+actions);
                    } catch (Exception ex) {
                        System.out.println(ex);
                    }
                }
                else{
                    response = controller.send(choice);
                }
                log.appendText(response + "\n");
            }
        };

        EventHandler<ActionEvent> stopEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {

            }
        };

        EventHandler<ActionEvent> clearEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                log.deleteText(0, log.getLength());
            }
        };

        EventHandler<ActionEvent> connectEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                String response = controller.connectionRequest(address.getText(), Integer.parseInt(port.getText()));
                log.appendText(response +"\n");
            }
        };


        send.setOnAction(sendEvent);
        stop.setOnAction(stopEvent);
        clear.setOnAction(clearEvent);
        connect.setOnAction(connectEvent);

    }

    public void displaySchedule(){
            ScheduleDisplay scheduleDisplay = new ScheduleDisplay();
            Stage displayStage = new Stage();
            displayStage.show();
            scheduleDisplay.start(displayStage);
    }
}
