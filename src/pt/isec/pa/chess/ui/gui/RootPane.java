package pt.isec.pa.chess.ui.gui;

import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import pt.isec.pa.chess.model.ChessGameManager;
import pt.isec.pa.chess.ui.gui.components.ChessBoardCanvas;
import pt.isec.pa.chess.ui.gui.handlers.ChessMenuHandler;

import java.beans.PropertyChangeEvent;

/**
 * MVC do jogo de xadrez
 * */
public class RootPane extends BorderPane implements ChessMenuHandler.UIUpdateCallback {
    private ChessGameManager gameManager;
    private ChessMenuHandler menuHandler;
    private ChessGameMenu menuBar;
    private Label statusLabel;
    private ChessBoardCanvas boardCanvas;

    public RootPane(ChessGameManager gameManager) {
        this.gameManager = gameManager;
        createViews();
        registerListeners();
    }

    private void registerListeners() {
        gameManager.addPropertyChangeListener(ChessGameManager.PROPERTY_CURRENT_PLAYER, this::onCurrentPlayerChanged);
        gameManager.addPropertyChangeListener(ChessGameManager.PROPERTY_GAME_OVER, this::onGameOver);
        gameManager.addPropertyChangeListener(ChessGameManager.PROPERTY_NEW_GAME, this::onNewGame);
    }

    private void onCurrentPlayerChanged(PropertyChangeEvent evt) {
        statusLabel.setText("Vez de: " + evt.getNewValue());
    }

    private void onGameOver(PropertyChangeEvent evt) {
        statusLabel.setText("Jogo Terminado. Vencedor: " + evt.getNewValue());
    }

    private void onNewGame(PropertyChangeEvent evt)
    {
        statusLabel.setText("Vez de: " + gameManager.getCurrentTurn());
    }

    private void createViews() {
        menuHandler = new ChessMenuHandler(gameManager, this);

        menuBar = new ChessGameMenu(gameManager, menuHandler);

        statusLabel = new Label("Chess Game");

        setTop(menuBar);
        setBottom(statusLabel);

        boardCanvas = new ChessBoardCanvas(gameManager);
        setCenter(boardCanvas);
    }

    @Override
    public void onGameStateChanged() {
        boardCanvas.clear();
        statusLabel.setText("Vez de: " + gameManager.getCurrentTurn());
    }

    @Override
    public void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(null);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}