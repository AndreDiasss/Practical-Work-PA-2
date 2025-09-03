package pt.isec.pa.chess.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Class singleton que faz logs dos eventos no jogo de xadrez
 * Segue o padrão singleton e usa PropertyChangeSupport para observar
 */
public class ModelLog {
    private static ModelLog instance;

    public static final String LOG_ADDED = "log_added";
    public static final String LOGS_CLEARED = "logs_cleared";

    private final PropertyChangeSupport pcs;

    private final List<String> logs;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Construtor privado para certificar o padrão Singleton
     */
    private ModelLog() {
        pcs = new PropertyChangeSupport(this);
        logs = new ArrayList<>();
    }

    /**
     * Obtém a instancia singleton do ModelLog
     * @return Instância de MoldeLog
     */
    public static synchronized ModelLog getInstance() {
        if (instance == null) {
            instance = new ModelLog();
        }
        return instance;
    }

    /**
     * Adiciona um listener para property changes
     * @param listener O listener a adicionar
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    /**
     * Adiciona um listener para uma property change específica
     * @param propertyName O nome da propriedade para fazer listen
     * @param listener O listener a adicionar
     */
    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(propertyName, listener);
    }

    /**
     * Remove um property change listener
     * @param listener O listener a remover
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    /**
     * Remove o listener de uma property específica
     * @param propertyName O nome da property
     * @param listener O listener a remover
     */
    public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(propertyName, listener);
    }

    /**
     * Adiciona uma entrada no log
     * @param message A mensagem para o log
     */
    public void addLog(String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        String logEntry = "[" + timestamp + "] " + message;

        logs.add(logEntry);
        pcs.firePropertyChange(LOG_ADDED, null, logEntry);
    }

    /**
     * Adiciona uma log entry com um log level específico
     * @param level O nível do log (INFO, WARNING, ERROR)
     * @param message A mensagem do log
     */
    public void addLog(LogLevel level, String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        String logEntry = "[" + timestamp + "] " + message;

        logs.add(logEntry);
        pcs.firePropertyChange(LOG_ADDED, null, logEntry);
    }

    /**
     * Obtém todos os logs
     * @return Uma lista não editável de todos os logos
     */
    public List<String> getLogs() {
        return Collections.unmodifiableList(logs);
    }

    /**
     * Limpa todos os logs
     */
    public void clearLogs() {
        List<String> oldLogs = new ArrayList<>(logs);
        logs.clear();
        pcs.firePropertyChange(LOGS_CLEARED, oldLogs, logs);
    }

    /**
     * Enum para os níveis de log
     */
    public enum LogLevel {
        INFO, WARNING, ERROR
    }
}
