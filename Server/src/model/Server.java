package model;

import controller.IncorrectActionException;

import java.net.*;
import java.io.*;
import java.util.*;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class Server {
    private PrintWriter out;
    private Socket socket = null;
    private ServerSocket serverSocket = null;
    private ArrayList<String> schedule = new ArrayList<>();
    private int moduleCount = 0;
    private static final List<String> EARLY_SLOTS = List.of("09:00-10:00", "10:00-11:00", "11:00-12:00", "12:00-13:00", "13:00-14:00");

    public Server(int port) {
        try{
            serverSocket = new ServerSocket(port);
        }
        catch(IOException i){
            System.out.println(i);
        }
    }

    public Socket accept(){
        try {
            return serverSocket.accept();
        } catch(IOException i) {
            System.out.println(i);
            return null;
        }
    }

    public Server(Socket socket){
        try
        {
            this.socket = socket;//serverSocket.accept();
            this.out = new PrintWriter(socket.getOutputStream(), true);
        }
        catch(IOException i)
        {
            System.out.println(i);
        }
    }

    public void closeConnection(){
        try {
            sendMessage("Connection Terminated");
            socket.close();
            serverSocket.close();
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
        this.out.println(response);
    }

    //Separates choice from action
    public String processChoice(String message){
        try {
            if (message.contains("Add") || message.contains("Remove")) {
                String choice = message.substring(0, message.indexOf('|'));
                return choice;
            } else if (message.equals("Display") || message.equals("CLEAR") || message.equals("STOP")|| message.equals("Early Lectures")){
                //System.out.println("DISPLAY TEST");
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

        //DAY|TIME|ROOM
        String overlapCheck = action.substring(0,action.lastIndexOf('|'));
        overlapCheck = overlapCheck.substring(0,overlapCheck.lastIndexOf('|'));
        for(String s: schedule){
            String overlapCheckServer = s.substring(0,s.lastIndexOf('|'));
            overlapCheckServer = overlapCheckServer.substring(0,overlapCheckServer.lastIndexOf('|'));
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

    public String earlyLectures(){
        getTimeTable(); // sync in-memory schedule from file

        if (schedule.isEmpty()) return "Schedule is empty, nothing to shift.";

        // Get distinct days from schedule
        List<String> days = new ArrayList<>();
        for (String lecture : schedule) {
            String day = lecture.split("\\|")[0];
            if (!days.contains(day)) {
                days.add(day);
            }
        }

        ForkJoinPool pool = new ForkJoinPool();
        pool.invoke(new EarlyLecturesTask(days, 0, days.size() - 1));
        pool.shutdown();

        // Persist updated schedule to file
        try (FileWriter writer = new FileWriter("Schedule.txt")) {
            for (String s : schedule) writer.append(s).append("\n");
        } catch (Exception e) {
            return "ERROR saving: " + e.getMessage();
        }

        return "EARLY_DONE|" + schedule.toString();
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

    private class EarlyLecturesTask extends RecursiveAction {

        private final List<String> days; // list of distinct days to process
        private final int left;
        private final int right;

        EarlyLecturesTask(List<String> days, int left, int right) {
            this.days  = days;
            this.left  = left;
            this.right = right;
        }

        @Override
        protected void compute() {

            // When down to one day
            if (left == right) {
                shiftDay(days.get(left));
                return;
            }

            int mid = (left + right) / 2;

            EarlyLecturesTask leftTask  = new EarlyLecturesTask(days, left, mid);
            EarlyLecturesTask rightTask = new EarlyLecturesTask(days, mid + 1, right);

            leftTask.fork();     // left half of days on another thread
            rightTask.compute(); // right half of days on this thread
            leftTask.join();     // wait for left thread to finish
        }

        // Shifts all lectures for a single day to early slots
        private void shiftDay(String day) {
            List<String> dayLectures = new ArrayList<>();
            synchronized (schedule) {
                for (String s : schedule) {
                    if (s.split("\\|")[0].equals(day)) {
                        dayLectures.add(s);
                    }
                }
            }

            Set<String> usedEarlySlots = new HashSet<>();

            // Mark any early slots already in use
            for (String lecture : dayLectures) {
                String[] parts = lecture.split("\\|");
                if (EARLY_SLOTS.contains(parts[1])) {
                    usedEarlySlots.add(parts[1]);
                }
            }

            for (String lecture : dayLectures) {
                String[] parts = lecture.split("\\|");

                // Already in an early slot, skip
                if (EARLY_SLOTS.contains(parts[1])) {
                    continue;
                }

                // Find the first free early slot
                for (String slot : EARLY_SLOTS) {
                    if (!usedEarlySlots.contains(slot)) {
                        String shifted = parts[0] + "|" + slot + "|" + parts[2] + "|" + parts[3];
                        int i = schedule.indexOf(lecture);
                        if (i != -1) {
                            schedule.set(i, shifted);
                        }
                        usedEarlySlots.add(slot);
                        break;
                    }
                }
            }
        }
    }
}

