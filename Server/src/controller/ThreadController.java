package controller;

import model.Server;
import view.ServerView;

import java.util.concurrent.CountDownLatch;

public class ThreadController implements Runnable {
    private Server server;
    private ServerView view;

    public ThreadController(Server server, ServerView view) {
        this.server = server;
        this.view = view;
    }

    public void run() {
        try{
            //server.clientConnect();
            //server.getTimeTable();
            view.serverConnected();
            boolean more = true;

            while (more) {
                server.getTimeTable();
                String message = server.receiveMessage();
                String choice = server.processChoice(message);
                String action = server.processAction(message);

                switch (choice) {
                    case "Add" -> {
                        String serverResponse = server.addLecture(action);
                        view.status(serverResponse);
                        server.sendMessage(serverResponse);
                    }
                    case "Remove" -> {
                        String serverResponse = server.removeLecture(action);
                        view.status(message + serverResponse);
                        server.sendMessage(serverResponse);
                    }
                    case "Display" -> {
                        String scheduleString = "";
                        for (String s : server.getTimeTable()) {
                            scheduleString = scheduleString + s + "$";
                        }
                        view.status(message);
                        server.sendMessage(scheduleString);
                    }
                    case "CLEAR" -> {
                        server.clear();
                        view.status(message);
                        server.sendMessage("Successfully Cleared");
                    }
                    case "Early Lectures" -> {
                        view.status(message);
                        String serverResponse = server.earlyLectures();
                        server.sendMessage(serverResponse);
                    }
                    case "STOP" -> {
                        view.status(message);
                        server.closeConnection();
                        more = false;
                    }
                    default -> {
                        view.error(message);
                        server.sendMessage("ActionNotFound");
                    }
                }
            }
        }
        catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
