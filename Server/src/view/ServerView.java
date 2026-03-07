package view;

public interface ServerView {
    public void serverStartup(int port, String address);

    public void serverConnected();

    public void clientsRequest(String message);

    public void serverClosed();

    public void status(String action);

    public void error(String message);
}
