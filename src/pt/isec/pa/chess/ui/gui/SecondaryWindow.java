package pt.isec.pa.chess.ui.gui;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pt.isec.pa.chess.model.ChessGameManager;

public class SecondaryWindow {

    public static void open(ChessGameManager gameManager) {
        Platform.runLater(() -> {
            RootPane secondRoot = new RootPane(gameManager);
            Scene scene = new Scene(secondRoot, 800, 600);

            Stage secondStage = new Stage();
            secondStage.setTitle("PA Chess Game - Segunda Janela");
            secondStage.setScene(scene);
            secondStage.setMinWidth(600);
            secondStage.setMinHeight(400);
            secondStage.show();
        });
    }
}