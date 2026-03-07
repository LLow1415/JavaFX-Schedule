package controller;

import model.GetAddress;
import model.Server;
import view.ServerView;

public class ServerController {
    private Server server;
    private ServerView view;

    public ServerController(ServerView view) {
        this.view = view;
    }

    public void start(int port){
        GetAddress address = new GetAddress();
        view.serverStartup(port,address.getAddress());
        server = new Server(port);
        server.getTimeTable();
        view.serverConnected();
        boolean more = true;

        while(more){
            String message = server.receiveMessage();
            if(message.equals(null)){

            }
            String choice = server.processChoice(message);
            String action = server.processAction(message);

            switch (choice) {
                case "Add" -> {
                    String serverResponse = server.addLecture(action);
                    view.status(serverResponse+": "+message);
                    server.sendMessage(serverResponse);
                }
                case "Remove" -> {
                    String serverResponse = server.removeLecture(action);
                    view.status(message+serverResponse);
                    server.sendMessage(serverResponse);
                }
                case "Display" -> {
                    String scheduleString = "";
                    for(String s: server.getTimeTable()){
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
                case "STOP" -> {
                    view.status(message);
                    more = false;
                }
                default -> {
                    view.error(message);
                    server.sendMessage("ActionNotFound");
                }
            }
        }
        server.closeConnection();
    }

}
