package pt.isec.pa.chess.ui.gui;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import pt.isec.pa.chess.model.ChessGameManager;
import pt.isec.pa.chess.model.ModelLog;

/**
 * Classe da aplicação JavaFX para o jogo de xadrez
 * */
public class MainJFX extends Application {
    private ChessGameManager gameManager;
    private LogPane logPane;

    public MainJFX() {

    }

    @Override
    public void init(){
        gameManager = new ChessGameManager();

        ModelLog.getInstance().addLog(ModelLog.LogLevel.INFO, "Aplicação de xadrez iniciada");
    }

    @Override
    public void start(Stage stage) {
        RootPane root = new RootPane(gameManager);

        Scene scene = new Scene(root, 800, 600);

        stage.setScene(scene);
        stage.setTitle("PA Chess Game");
        stage.setMinWidth(600);
        stage.setMinHeight(400);

        Stage logStage = new Stage();
        logPane = new LogPane();
        Scene logScene = new Scene(logPane, 600, 400);
        logStage.setScene(logScene);
        logStage.setTitle("Logs de jogo");
        logStage.setX(stage.getX()+50);
        logStage.setY(stage.getY()+50);

        SoundManager.setEnabled(true);

        SecondaryWindow.open(gameManager);

        stage.setOnCloseRequest(e -> {
            logPane.cleanup();
            logStage.close();
        });

        stage.show();
        logStage.show();

        ModelLog.getInstance().addLog(ModelLog.LogLevel.INFO, "UI do xadrez inicializado");
    }
}
