package model;

import controller.IncorrectActionException;

import java.net.*;
import java.io.*;
import java.util.*;
import java.io.FileWriter;
import java.util.ArrayList;
import java.io.BufferedWriter;

public class Server {
    private PrintWriter out;
    private Socket socket = null;
    private ServerSocket serverSocket = null;
    private ArrayList<String> schedule = new ArrayList<>();
    //private ArrayList<String> moduleList = new ArrayList<>();
    private int moduleCount = 0;

    public Server(int port) {
        //Starts server and waits for a connection
        try
        {
            serverSocket = new ServerSocket(port);
            socket = serverSocket.accept();
            out = new PrintWriter(socket.getOutputStream(), true);
        }
        catch(IOException i)
        {
            System.out.println(i);
        }
    }

    public String closeConnection(){
        try {
            socket.close();
            return "Connection Terminated";
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String receiveMessage(){
        String m = "";
            try
            {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                m = in.readLine();
                return m;

            }
            catch(IOException i)
            {
                return "Unable to Receive, Exception " +i;
        }
    }

    public void sendMessage(String response){
        System.out.println("Before send "+response);
        this.out.println(response);
    }

    //Separates choice from action
    public String processChoice(String message){
        try {
            if (message.contains("Add") || message.contains("Remove")) {
                String choice = message.substring(0, message.indexOf('|'));
                return choice;
            } else if (message.equals("Display") || message.equals("CLEAR") || message.equals("STOP")) {
                System.out.println("DISPLAY TEST");
                return message;

            } else{
                throw new IncorrectActionException("ActionNotFound");
            }

        } catch (IncorrectActionException e){
            return "ActionNotFound";
        }
    }

    //separates action from choice
    public String processAction(String message){
        String actions = message.substring(message.indexOf('|')+1);
        return actions;
    }

    //Attempts to add lecture
    //Action|Day|Time|Room|Module
    public String addLecture(String action){
        String module = action.substring(action.lastIndexOf('|')+1);
        if(moduleCheck(module)){
            return "ERROR, COURSE ALREADY HAS 5 MODULES";
        }

        String overlapCheck = action.substring(0,action.lastIndexOf('|')+1);
        for(String s: schedule){
            String overlapCheckServer = s.substring(0,s.lastIndexOf('|')+1);
            if(overlapCheckServer.equals(overlapCheck)){
                return "ERROR, LECTURE OVERLAPS";
            }
        }

        //Adds Modules to Schedule.txt
        try(FileWriter writer = new FileWriter("Schedule.txt",true)){
            schedule.add(action);
            writer.append(action+"\n");
            return action+" Successfully Added";
        } catch (Exception e) {
            System.out.println("Unable to Find Schedule.txt: " +e);
            throw new RuntimeException(e);

        }
    }
    //DAY|TIMESLOT|ROOM|MODULE
    public String removeLecture(String action){
        //String lectureCheck = action.substring(0,action.lastIndexOf('|'));
        for(String s: schedule) {
            if(s.equals(action)) {
                try(FileWriter writer = new FileWriter("Schedule.txt")){
                    schedule.remove(action);
                    for(String a: schedule){
                        writer.append(a+"\n");
                    }
                    return "Successfully Removed, Slot is Now Available";
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return "ERROR, LECTURE DOES NOT EXIST";
    }

    public ArrayList<String> getTimeTable(){
        File scheduleFile = new File("Schedule.txt");
        if(scheduleFile.exists()){
            try(FileReader reader = new FileReader("Schedule.txt")) {
                schedule = new ArrayList<String>(reader.readAllLines());
                return schedule;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else{
            try{
                scheduleFile = new File("Schedule.txt");
                scheduleFile.createNewFile();
                schedule = getTimeTable();
                return schedule;
            } catch (IOException ex) {
                System.out.println("Unable to Create Schedule.txt: " +ex);
                throw new RuntimeException(ex);
            }
        }
    }

    public void clear(){
        try(FileWriter writer = new FileWriter("Schedule.txt")){
            writer.append("");
            getTimeTable();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try(FileWriter writer = new FileWriter("Modules.txt")){
            writer.append(Integer.toString(0));
            moduleCount = 0;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean moduleCheck(String module){
        File moduleFile = new File("Modules.txt");

        if(moduleFile.exists()){
            try(FileReader reader = new FileReader("Modules.txt")) {
                moduleCount = Integer.parseInt(String.valueOf(reader.readAllAsString().charAt(0)));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else{
            try{
                moduleFile = new File("Modules.txt");
                moduleFile.createNewFile();
                FileWriter writer = new FileWriter("Modules.txt");
                writer.append("0");
            } catch (IOException ex) {
                System.out.println("Unable to Create Modules.txt: " +ex);
                throw new RuntimeException(ex);
            }
        }

        String sentModule;
        for(int i = 0; i< schedule.size(); i++){
            sentModule = schedule.get(i).substring(schedule.get(i).lastIndexOf('|')+1);
            if(module.equals(sentModule)){
                return false;
            }
        }
        if(moduleCount<=4){
            moduleCount++;
            try(FileWriter writer = new FileWriter("Modules.txt")){
                writer.append(Integer.toString(moduleCount));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return false;
        }
        return true;
    }
}

