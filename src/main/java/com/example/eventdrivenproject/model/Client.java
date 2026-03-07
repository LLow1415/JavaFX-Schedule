package com.example.eventdrivenproject.model;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Client {
    private Socket socket;
    private PrintWriter out;

    private List<String> schedule = new ArrayList<>();

    public String connect(String address, int port){
        try {
            socket = new Socket(address, port);
            out = new PrintWriter(socket.getOutputStream(),true);
            return "Connection DeTerminated";
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendMessage(String request){
        this.out.println(request);
    }

    public String recieveMessage(){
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

    public List<String> viewSchedule(String lectures) {
        List<String> schedule = new ArrayList<>();
        String lecture = "";

        for(int i = 0; i<lectures.length(); i++){
            if(lectures.charAt(i) != '$') {
                lecture += lectures.charAt(i);
            } else{
                schedule.add(lecture);
                lecture = "";
            }
        }
        return schedule;
    }

    public String stopConnection() throws IOException {
        this.out.println("STOP");
        socket.close();
        return "Connection Terminated";
    }

    public List<List<String>> getData(List<String> schedule) {
        List<String> lectureInfo = new ArrayList<>();
        List<List<String>> timetableData = new ArrayList<>();
        int i = 0;

        //Extracts Lecture info, and turns it into multiple parts
        for(String message: schedule){
            String day = message.substring(0, message.indexOf('|'));
            String timeRoomModule = message.substring(message.indexOf('|')+1);
            String time = timeRoomModule.substring(0, timeRoomModule.indexOf(':'));
            String room = timeRoomModule.substring(timeRoomModule.indexOf('|')+1,timeRoomModule.lastIndexOf('|'));
            String module = timeRoomModule.substring(timeRoomModule.lastIndexOf('|')+1);
            //Converts the day and hour into integer positions for array position later on
            int dayPos = getDayPos(day);
            int hourPos = getHourPos(time);

            //Adds lecture to List
            lectureInfo.add(Integer.toString(hourPos));
            lectureInfo.add(Integer.toString(dayPos));
            lectureInfo.add(module);
            lectureInfo.add(room);

            timetableData.add(lectureInfo);
            lectureInfo = new ArrayList<>();
        }
        return timetableData;
    }

    public int getDayPos(String day){
        int dayPos = 0;

        if(day.equals("Monday")){
            dayPos = 1;
        } else if (day.equals("Tuesday")) {
            dayPos = 2;
        } else if (day.equals("Wednesday")) {
            dayPos = 3;
        }else if (day.equals("Thursday")) {
            dayPos = 4;
        }else if (day.equals("Friday")) {
            dayPos = 5;
        }
        return dayPos;
    }

    public int getHourPos(String hour){
        int hourPos = 0;
        if (hour.equals("10")) {
            hourPos = 1;
        } else if (hour.equals("11")) {
            hourPos = 2;
        }else if (hour.equals("12")) {
            hourPos = 3;
        }else if (hour.equals("13")) {
            hourPos = 4;
        }else if (hour.equals("14")) {
            hourPos = 5;
        } else if (hour.equals("15")) {
            hourPos = 6;
        }else if (hour.equals("16")) {
            hourPos = 7;
        }else if (hour.equals("17")) {
            hourPos = 8;
        }
        return hourPos;
    }

}
