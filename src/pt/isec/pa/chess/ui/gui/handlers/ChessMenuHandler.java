package pt.isec.pa.chess.ui.gui.handlers;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;
import pt.isec.pa.chess.model.ChessGameManager;
import pt.isec.pa.chess.ui.gui.callbacks.MenuCallback;

import java.io.File;
import java.util.Optional;

/**
 * Gere as ações de menu do jogo de xadrez
 */
public class ChessMenuHandler implements MenuCallback {
    private final ChessGameManager gameManager;
    private final UIUpdateCallback uiCallback;

    public ChessMenuHandler(ChessGameManager gameManager, UIUpdateCallback uiCallback) {
        this.gameManager = gameManager;
        this.uiCallback = uiCallback;
    }

    @Override
    public void onNewGame() {
        Dialog<Pair<String, String>> dialog = createNewGameDialog();
        Optional<Pair<String, String>> result = dialog.showAndWait();

        result.ifPresent(playerNames -> {
            gameManager.createNewGame(playerNames.getKey(), playerNames.getValue());
            uiCallback.onGameStateChanged();
        });
    }

    @Override
    public void onLoadGame(File file) {
        try {
            gameManager.loadGame(file.getAbsolutePath());
            uiCallback.onGameStateChanged();
            uiCallback.showInfo("Game loaded successfully");
        } catch (Exception e) {
            uiCallback.showError("Failed to load the game: " + e.getMessage());
        }
    }

    @Override
    public void onSaveGame(File file) {
        try {
            gameManager.saveGame(file.getAbsolutePath());
            uiCallback.showInfo("Game saved successfully.");
        } catch (Exception ex) {
            uiCallback.showError("Failed to save the game: " + ex.getMessage());
        }
    }

    @Override
    public void onImportGame(File file) {
        try {
            gameManager.importPartialGame(file.getAbsolutePath());
            uiCallback.showInfo("Game imported successfully.");
            uiCallback.onGameStateChanged();
        } catch (Exception ex) {
            uiCallback.showError("Failed to import game: " + ex.getMessage());
        }
    }

    @Override
    public void onExportGame(File file) {
        try {
            gameManager.exportPartialGame(file.getAbsolutePath());
            uiCallback.showInfo("Game exported successfully.");
        } catch (Exception ex) {
            uiCallback.showError("Failed to export game: " + ex.getMessage());
        }
    }

    private Dialog<Pair<String, String>> createNewGameDialog() {
        Dialog<Pair<String, String>> dialog = new Dialog<>();
        dialog.setTitle("New Game");
        dialog.setHeaderText("Enter Player Names");

        ButtonType okButtonType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField whitePlayerNameField = new TextField();
        whitePlayerNameField.setText(gameManager.getWhitePlayerName());
        TextField blackPlayerNameField = new TextField();
        blackPlayerNameField.setText(gameManager.getBlackPlayerName());

        grid.add(new Label("White Player"), 0, 0);
        grid.add(whitePlayerNameField, 1, 0);
        grid.add(new Label("Black Player"), 0, 1);
        grid.add(blackPlayerNameField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Platform.runLater(() -> whitePlayerNameField.requestFocus());

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return new Pair<>(whitePlayerNameField.getText(), blackPlayerNameField.getText());
            }
            return null;
        });

        return dialog;
    }

    /**
     * Interface para callbacks de UI do menu handler para o UI
     */
    public interface UIUpdateCallback {
        void onGameStateChanged();
        void showInfo(String message);
        void showError(String message);
    }
}