package pt.isec.pa.chess.ui.gui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import pt.isec.pa.chess.model.ModelLog;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * LogPane - Componente de JavaFX para mostrar e gerir os logs
 */
public class LogPane extends BorderPane {
    private final ModelLog modelLog;
    private final ListView<String> logListView;
    private Button clearButton;

    /**
     * Construtor
     */
    public LogPane(){
        this.modelLog = ModelLog.getInstance();
        this.logListView = new ListView<>();
        createViews();
        registerHandlers();
        update();
    }

    /**
     * Limpeza para quando o pane já nao é necessário
     */
    public void cleanup()
    {
        modelLog.removePropertyChangeListener(ModelLog.LOG_ADDED, this::onLogAdded);
        modelLog.removePropertyChangeListener(ModelLog.LOGS_CLEARED, this::onLogsCleared);
    }

    private void createViews()
    {
        clearButton = new Button("Clear Logs");

        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10));
        buttonBox.getChildren().add(clearButton);

        setCenter(logListView);
        setBottom(buttonBox);

        setPadding(new Insets(10));
        setPrefSize(600,400);
    }

    private void registerHandlers() {
        clearButton.setOnAction(e -> modelLog.clearLogs());

        modelLog.addPropertyChangeListener(ModelLog.LOG_ADDED, this::onLogAdded);
        modelLog.addPropertyChangeListener(ModelLog.LOGS_CLEARED, this::onLogsCleared);
    }

    private void onLogAdded(PropertyChangeEvent evt) {
        String newLog = (String) evt.getNewValue();
        logListView.getItems().add(newLog);
        logListView.scrollTo(logListView.getItems().size()-1);
    }

    private void onLogsCleared(PropertyChangeEvent evt) {
        logListView.getItems().clear();
    }

    private void update()
    {
        logListView.getItems().clear();
        logListView.getItems().addAll(modelLog.getLogs());
    }
}
