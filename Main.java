package java_project;

import java_project.Utils.Manager;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application
{
    private MyApplication app;

    @Override
    public void start(Stage primaryStage)
    {
        app = new MyApplication();
        app.start(primaryStage);
    }

    public static void main(String[] args)
    {
        try
        {
            Manager.loadFiles();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.err.println("Quitting the program for the reasons mentioned above.");
            return;
        }

        //launch(args); // Launches the JavaFX application
        launch(args);

        Manager.saveAll();
    }
};
