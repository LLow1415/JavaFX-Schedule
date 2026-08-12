import controller.ServerController;
import model.Server;
import view.ServerCLI;
import view.ServerView;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

public class Main {
    public static void main(String args[])
    {
        ServerView view = new ServerCLI();
        ServerController controller = new ServerController(view);
        controller.start(6000, 16);

    }

}
