package com.example.eventdrivenproject.model;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class MainModel {
    private Socket socket;
    private PrintWriter out;
    private InputStream input;

    private List<String> schedule = new ArrayList<>();

    public String connect(String address, int port){
        try {
            socket = new Socket(address, port);
            input = socket.getInputStream();
            out = new PrintWriter(socket.getOutputStream(),true);
            return "Connection Successful";
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public String attemptToAdd(String choice, String actions) {
        for(int i = 0; i< viewSchedule().size(); i++){
            if(actions.equals(viewSchedule().get(i))){
                return " Lecture already Exists";
            }
        }
        String duplicateCheck = actions.substring(0,actions.lastIndexOf('|'));
        for(int i = 0; i < viewSchedule().size(); i++){
            if(viewSchedule().contains(duplicateCheck)){
                return " Room unavailable at this time";
            }
        }
        //String response = sendMessage(choice+actions);
        sendMessage(choice+actions);
        return "Filler";
    }

    public String attemptToRemove(String choice, String actions) {
        //Attempt to Find
        for(int i = 0; i< viewSchedule().size(); i++){
            if(actions.equals(viewSchedule().get(i))){
                schedule.remove(actions);
                //removeLecture();
                sendMessage(choice+actions);
                return " Successfully Removed";
            }
        }
        return "Not Found";
    }

    public void sendMessage(String request){
        this.out.println(request);
    }

    public List<String> viewSchedule() {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                schedule.add(line);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return schedule;
    }

    public String stopConnection() throws IOException {
        socket.close();
        return "Connection Terminated";
    }

    public void removeLecture(){
        for(String s: schedule){
            this.out.println(s);
        }
    }
}
