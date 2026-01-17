package com.example.interfazproyecto1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("hello-view.fxml")
        );

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(
                HelloApplication.class.getResource(
                        "/com/example/interfazproyecto1/styles.css"
                ).toExternalForm()
        );

        stage.setScene(scene);
        stage.setTitle("Xarxa de llibres");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}