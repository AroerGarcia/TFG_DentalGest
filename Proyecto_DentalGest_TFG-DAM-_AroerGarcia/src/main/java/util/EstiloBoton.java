package util;

import javafx.scene.control.Button;

public class EstiloBoton {

    // Colores
    private static final String COLOR_NORMAL  = "#4d6f85";
    private static final String COLOR_HOVER   = "#6d7275";
    private static final String COLOR_CLICK   = "#93b8a8";

    public static void aplicar(Button btn) {

        String base =
                "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;";

        btn.setStyle("-fx-background-color: " + COLOR_NORMAL + ";" + base);

        btn.setOnMouseEntered(e ->
                btn.setStyle("-fx-background-color: " + COLOR_HOVER + ";" + base + "-fx-cursor: hand;"));

        btn.setOnMouseExited(e ->
                btn.setStyle("-fx-background-color: " + COLOR_NORMAL + ";" + base));

        btn.setOnMousePressed(e ->
                btn.setStyle("-fx-background-color: " + COLOR_CLICK + ";" + base + "-fx-cursor: hand;"));

        btn.setOnMouseReleased(e ->
                btn.setStyle("-fx-background-color: " + COLOR_NORMAL + ";" + base + "-fx-cursor: hand;"));
    }

    public static void aplicar(Button btn, String colorNormal, String colorHover, String colorClick) {
        String base =
                "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;";

        btn.setStyle("-fx-background-color: " + colorNormal + ";" + base);

        btn.setOnMouseEntered(e ->
                btn.setStyle("-fx-background-color: " + colorHover + ";" + base + "-fx-cursor: hand;"));

        btn.setOnMouseExited(e ->
                btn.setStyle("-fx-background-color: " + colorNormal + ";" + base));

        btn.setOnMousePressed(e ->
                btn.setStyle("-fx-background-color: " + colorClick + ";" + base + "-fx-cursor: hand;"));

        btn.setOnMouseReleased(e ->
                btn.setStyle("-fx-background-color: " + colorNormal + ";" + base + "-fx-cursor: hand;"));
    }
}