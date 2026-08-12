package controller;

import model.GetAddress;
import model.Server;
import view.ServerView;

import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerController {
    private Server server;
    private ServerView view;

    public ServerController(ServerView view) {
        this.view = view;
    }

    public void start(int port, int threadLimit) {
        GetAddress address = new GetAddress();
        view.serverStartup(port, address.getAddress());
        server = new Server(port);

        ExecutorService threadPool = Executors.newFixedThreadPool(threadLimit);

        while(true) {
            Socket clientSocket = server.accept(); // BLOCKS until someone connects
            Server clientServer = new Server(clientSocket);
            threadPool.submit(new ThreadController(clientServer, view));
        }
    }
}
