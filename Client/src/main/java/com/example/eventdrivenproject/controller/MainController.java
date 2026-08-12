package com.example.eventdrivenproject.controller;

import com.example.eventdrivenproject.model.Client;
import com.example.eventdrivenproject.view.MainView;
import com.example.eventdrivenproject.view.Warning;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.concurrent.Task;

public class MainController extends Task<String>{
    private Client model = new Client();
    private MainView view;
    private String n;

    @Override
    protected String call() throws Exception {
        updateMessage("    Processing... ");
        String result = recieve(n);
        updateMessage("    Done.  ");
        return result;
    }

    public MainController(Client model, MainView view){
        this.model = model;
        this.view = view;
    }

    public String send(String message){
        model.sendMessage(message);
        String response = "";//model.recieveMessage();

        return response;
    }

    public String recieve(String message) {
        n = message;
        String response = model.recieveMessage();

        if (message.equals("Display")) {
            try {
                displayView(message, response);
                return "Displaying Schedule";
            } catch (IOException e) {
                return "Cannot Display Table: " +e;
            }
        }
        else if(response.equals("ActionNotFound")){
            Warning warning = new Warning();
            warning.incorrectAction(message);
        }
        return response;
    }

    public void displayView(String message, String timetableData) throws IOException {
        List<String> schedule = model.viewSchedule(timetableData);

        List<List<String>> timetable = model.getData(schedule);

        view.displaySchedule(timetable);
    }


    public String connectionRequest(String address, int port){
        String oppositeOfHenry = model.connect(address,port);
        return oppositeOfHenry;
    }

    public String stopEvent(String response) {
        try {
            model.stopConnection();
            return "";
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}


