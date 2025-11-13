import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class TrafficLightSimulator extends Application {

    // Traffic lights
    private Circle nsRed, nsYellow, nsGreen;
    private Circle ewRed, ewYellow, ewGreen;
    private Circle pedNS, pedEW;

    // Control
    private boolean running = true;
    private Thread trafficThread;
    private Label statusLabel;

    // Timer values in milliseconds
    private int redDuration = 4000;
    private int greenDuration = 4000;
    private int yellowDuration = 2000;
    private int pedDuration = 3000;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Advanced Thread-Based Traffic Light Simulator");

        // ------------------ North-South Lights ------------------
        nsRed = createLight(Color.DARKRED);
        nsYellow = createLight(Color.DARKGOLDENROD);
        nsGreen = createLight(Color.DARKGREEN);
        VBox nsLights = new VBox(10, nsRed, nsYellow, nsGreen);
        nsLights.setAlignment(Pos.CENTER);
        nsLights.setStyle("-fx-background-color: black; -fx-padding: 10px; -fx-border-color: gray; -fx-border-width: 2;");
        Label nsLabel = new Label("North-South Road");
        nsLabel.setFont(Font.font(14));
        nsLabel.setTextFill(Color.DARKBLUE);
        VBox nsBox = new VBox(5, nsLabel, nsLights);
        nsBox.setAlignment(Pos.CENTER);

        // ------------------ East-West Lights ------------------
        ewRed = createLight(Color.DARKRED);
        ewYellow = createLight(Color.DARKGOLDENROD);
        ewGreen = createLight(Color.DARKGREEN);
        VBox ewLights = new VBox(10, ewRed, ewYellow, ewGreen);
        ewLights.setAlignment(Pos.CENTER);
        ewLights.setStyle("-fx-background-color: black; -fx-padding: 10px; -fx-border-color: gray; -fx-border-width: 2;");
        Label ewLabel = new Label("East-West Road");
        ewLabel.setFont(Font.font(14));
        ewLabel.setTextFill(Color.DARKBLUE);
        VBox ewBox = new VBox(5, ewLabel, ewLights);
        ewBox.setAlignment(Pos.CENTER);

        // ------------------ Pedestrian Lights ------------------
        pedNS = createLight(Color.DARKGRAY);
        pedEW = createLight(Color.DARKGRAY);
        VBox pedBoxNS = new VBox(5, new Label("Pedestrian NS"), pedNS);
        pedBoxNS.setAlignment(Pos.CENTER);
        VBox pedBoxEW = new VBox(5, new Label("Pedestrian EW"), pedEW);
        pedBoxEW.setAlignment(Pos.CENTER);

        HBox lightsRow = new HBox(40, nsBox, ewBox, pedBoxNS, pedBoxEW);
        lightsRow.setAlignment(Pos.CENTER);

        // ------------------ Buttons ------------------
        Button startBtn = new Button("Start");
        Button stopBtn = new Button("Stop");
        Button resetBtn = new Button("Reset");

        startBtn.setOnAction(e -> startSimulation());
        stopBtn.setOnAction(e -> stopSimulation());
        resetBtn.setOnAction(e -> resetSimulation());

        HBox buttonBox = new HBox(20, startBtn, stopBtn, resetBtn);
        buttonBox.setAlignment(Pos.CENTER);

        // ------------------ Status Label ------------------
        statusLabel = new Label("Status: Waiting to start...");
        statusLabel.setFont(Font.font(16));
        statusLabel.setTextFill(Color.DARKGREEN);

        VBox root = new VBox(30, lightsRow, buttonBox, statusLabel);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f0f0f0; -fx-padding: 20px;");

        Scene scene = new Scene(root, 700, 400);
        stage.setScene(scene);
        stage.show();
    }

    private Circle createLight(Color color) {
        Circle c = new Circle(25);
        c.setFill(color);
        c.setStroke(Color.GRAY);
        c.setStrokeWidth(2);
        return c;
    }

    private void startSimulation() {
        if (trafficThread != null && trafficThread.isAlive()) return;

        running = true;
        trafficThread = new Thread(() -> {
            try {
                while (running) {
                    // NORTH-SOUTH Green, EW Red, Ped NS Red
                    setLights(true, false, false, false, false, true, false, true);
                    updateStatus("North-South Green / East-West Red / Pedestrian NS Stop / Ped EW Go");
                    Thread.sleep(greenDuration);

                    // NS Yellow, EW Red, Ped NS Stop
                    setLights(false, true, false, false, false, true, false, false);
                    updateStatus("North-South Yellow / East-West Red / Pedestrian NS Stop");
                    Thread.sleep(yellowDuration);

                    // NS Red, EW Green, Ped NS Go, Ped EW Stop
                    setLights(true, false, false, true, false, false, true, false);
                    updateStatus("North-South Red / East-West Green / Pedestrian NS Go / Ped EW Stop");
                    Thread.sleep(greenDuration);

                    // NS Red, EW Yellow, Ped EW Stop
                    setLights(true, false, false, false, true, false, false, false);
                    updateStatus("North-South Red / East-West Yellow / Pedestrian EW Stop");
                    Thread.sleep(yellowDuration);
                }
            } catch (InterruptedException e) {
                System.out.println("Simulation stopped.");
            }
        });
        trafficThread.setDaemon(true);
        trafficThread.start();
    }

    private void stopSimulation() {
        running = false;
        if (trafficThread != null) trafficThread.interrupt();
        setLights(false, false, false, false, false, false, false, false);
        updateStatus("Simulation stopped.");
    }

    private void resetSimulation() {
        stopSimulation();
        startSimulation();
        updateStatus("Simulation reset.");
    }

    private void setLights(boolean nsRedOn, boolean nsYellowOn, boolean nsGreenOn,
                           boolean ewRedOn, boolean ewYellowOn, boolean ewGreenOn,
                           boolean pedNSOn, boolean pedEWOn) {
        Platform.runLater(() -> {
            nsRed.setFill(nsRedOn ? Color.RED : Color.DARKRED);
            nsYellow.setFill(nsYellowOn ? Color.YELLOW : Color.DARKGOLDENROD);
            nsGreen.setFill(nsGreenOn ? Color.LIMEGREEN : Color.DARKGREEN);

            ewRed.setFill(ewRedOn ? Color.RED : Color.DARKRED);
            ewYellow.setFill(ewYellowOn ? Color.YELLOW : Color.DARKGOLDENROD);
            ewGreen.setFill(ewGreenOn ? Color.LIMEGREEN : Color.DARKGREEN);

            pedNS.setFill(pedNSOn ? Color.LIMEGREEN : Color.DARKGRAY);
            pedEW.setFill(pedEWOn ? Color.LIMEGREEN : Color.DARKGRAY);
        });
    }

    private void updateStatus(String message) {
        Platform.runLater(() -> statusLabel.setText("Status: " + message));
    }

    @Override
    public void stop() {
        running = false;
        if (trafficThread != null) trafficThread.interrupt();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
