package airline.ui;

import airline.service.AirlineReservationSystem;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AirlineReservationApp extends Application {

    @Override
    public void start(Stage primaryStage) {

        AirlineReservationSystem system =
                new AirlineReservationSystem();

        MainView mainView = new MainView(system);

        Scene scene = new Scene(mainView, 1000, 700);

        primaryStage.setTitle("Airline Reservation System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

