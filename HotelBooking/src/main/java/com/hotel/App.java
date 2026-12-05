package com.hotel;

import com.hotel.controller.PaymentController;
import com.hotel.model.DataStore;
import com.hotel.model.Reservation;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * App - the main class that starts the Hotel Booking System.
 */
public class App extends Application {

    // One scene for the whole app; we only change its content (root)
    private static Scene scene;

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load the saved data from the CSV files when the program starts
        DataStore.loadAll();

        // The first window that opens: Login
        Parent root = FXMLLoader.load(getClass().getResource("View/Login.fxml"));
        scene = new Scene(root, 1000, 650);
        primaryStage.setTitle("Hotel Booking System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Used by all team members to move between windows
    // Example: App.setRoot("View/Dashboard");
    public static void setRoot(String fxml) throws IOException {
        Parent root = FXMLLoader.load(App.class.getResource(fxml + ".fxml"));
        scene.setRoot(root);
    }

    // Opens the Payment screen for the selected reservation
    public static void showPayment(Reservation reservation) throws IOException {

        // Load the Payment FXML file
        FXMLLoader loader = new FXMLLoader(App.class.getResource("View/Payment.fxml"));

        // Load the FXML layout (this also runs initialize() in PaymentController)
        Parent root = loader.load();

        // Get the PaymentController instance
        PaymentController controller = loader.getController();

        // Pass the selected reservation to the PaymentController
        controller.setReservation(reservation);

        // Display the Payment screen
        scene.setRoot(root);
    }

    // Program entry point: launch() starts JavaFX and calls start()
    public static void main(String[] args) {
        launch(args);
    }
}