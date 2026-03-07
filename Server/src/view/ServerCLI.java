package view;

public class ServerCLI implements ServerView {

    @Override
    public void serverStartup(int port, String address){
        System.out.println("Server started");
        System.out.println("\nServer Port: "+port);
        System.out.print("\nServer Address: ");
        System.out.println(address + "\n");
        System.out.println("Waiting for a client ...");
    }

    @Override
    public void serverConnected(){
        System.out.println("Client accepted");
    }

    @Override
    public void clientsRequest(String message){
        System.out.println(message);
    }

    @Override
    public void serverClosed(){
        System.out.println("Closing connection");
    }

    @Override
    public void status(String action){
        System.out.println(action);
    }

    @Override
    public void error(String message){
        System.out.println(message);
    }
}
