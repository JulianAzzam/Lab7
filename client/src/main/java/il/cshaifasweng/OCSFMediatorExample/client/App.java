package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    private PrimaryController controller;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("primary.fxml"));
        stage.setScene(new Scene(loader.load()));
        controller = loader.getController();
        controller.subscribe();
        stage.setTitle("Tic-Tac-Toe");
        stage.setResizable(false);
        stage.show();
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.dispose();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
