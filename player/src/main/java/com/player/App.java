package com.player;

import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.io.IOException;

/**
	@author Ellie Pike, selisine@duck.com
*/ 
public class App extends Application {

    private static Scene scene;
    private static Stage stageCopy;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("main"), 640, 480);
        stageCopy = stage;
        stage.setScene(scene);
        stage.show();
        // MIGHT need this if i want to write the current playlist to its file
        // stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
        //     @Override
        //     public void handle(WindowEvent event) {
        //         try {
        //             System.out.println("Closed!");
        //             stop();
        //         } catch (Exception e) {
        //             e.printStackTrace();
        //         }
        //     }
        // });
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

    public static Stage getStage(){
        return stageCopy;
    }

}