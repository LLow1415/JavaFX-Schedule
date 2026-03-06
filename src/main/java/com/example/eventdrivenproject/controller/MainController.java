package com.example.eventdrivenproject.controller;

import com.example.eventdrivenproject.model.MainModel;
import com.example.eventdrivenproject.view.MainView;

import java.io.IOException;
import java.util.List;

public class MainController {
    private MainModel model = new MainModel();
    private MainView view;

    public MainController(MainModel model, MainView view){
        this.model = model;
        this.view = view;
    }

    public String getChoice(String choice, String actions) throws IOException {
        String response = "";
        System.out.print(1);
        Boolean check = true;
        switch (choice){
            case "Add" -> {
                model.sendMessage(choice+actions);
                return actions + response;
            }
            case "Remove" -> {
                response = model.attemptToRemove(choice, actions);
                return actions + response;
            }
            case "Display" -> {
                displayView();
            }
            case "Other" -> {

            }
        }
        return "ERROR";
    }

    public void displayView() throws IOException {
        //List<String> schedule = model.viewSchedule();
        view.displaySchedule();
    }

    public String connectionRequest(String address, int port){
        model.connect(address,port);
        return "kelp";
    }
}
