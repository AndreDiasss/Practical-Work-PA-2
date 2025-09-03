package pt.isec.pa.chess.ui.gui;

import javafx.application.Platform;
import javafx.scene.control.MenuBar;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import pt.isec.pa.chess.model.ChessGameManager;
import pt.isec.pa.chess.ui.gui.callbacks.MenuCallback;

import java.io.File;

public class ChessGameMenu extends MenuBar{
    private ChessGameManager gameManager;
    private MenuCallback callback;
    private MenuItem newGame;
    private MenuItem openFile;
    private MenuItem saveFile;
    private MenuItem importFile;
    private MenuItem exportFile;
    private MenuItem exit;
    private RadioMenuItem learningMode;
    private RadioMenuItem normalMode;
    private CheckMenuItem showMovesItem;
    private MenuItem undo;
    private MenuItem redo;
    private CheckMenuItem soundToggle;
    private ToggleGroup languageGroup;
    private RadioMenuItem langEN;
    private RadioMenuItem langBR;




    public ChessGameMenu(ChessGameManager gameManager, MenuCallback callback) {
        this.gameManager = gameManager;
        this.callback = callback;
        createViews();
        registerHandlers();
        update();
    }

    private void createViews(){
        Menu gameMenu = new Menu("Game");
        newGame = new MenuItem("New Game");
        openFile = new MenuItem("Open File");
        saveFile = new MenuItem("Save File");
        importFile = new MenuItem("Import File");
        exportFile = new MenuItem("Export File");
        exit = new MenuItem("Exit");

        gameMenu.getItems().addAll(newGame, openFile, saveFile, importFile, exportFile, exit);

        Menu modeMenu = new Menu("Mode");
        ToggleGroup group = new ToggleGroup();
        normalMode = new RadioMenuItem("Normal");
        normalMode.setToggleGroup(group);
        normalMode.setSelected(true);
        learningMode = new RadioMenuItem("Learning");
        learningMode.setToggleGroup(group);

        showMovesItem = new CheckMenuItem("Show Possible Moves");
        undo = new MenuItem("Undo");
        redo = new MenuItem("Redo");

        // Nao mostrar logo as learning mode features
        showMovesItem.setDisable(true);
        undo.setDisable(true);
        redo.setDisable(true);

        soundToggle = new CheckMenuItem("Enable Sound");
        soundToggle.setSelected(SoundManager.isEnabled());
        modeMenu.getItems().add(soundToggle);

        Menu languageMenu = new Menu("Language");

        languageGroup = new ToggleGroup();
        langEN = new RadioMenuItem("English");
        langEN.setToggleGroup(languageGroup);
        langEN.setSelected(SoundManager.getLanguage().equals("en"));

        langBR = new RadioMenuItem("Português");
        langBR.setToggleGroup(languageGroup);
        langBR.setSelected(SoundManager.getLanguage().equals("br"));

        languageMenu.getItems().addAll(langEN, langBR);


        modeMenu.getItems().addAll(normalMode, learningMode, showMovesItem, undo, redo);

        getMenus().addAll(gameMenu, modeMenu,languageMenu);
    }

    private void registerHandlers() {
        newGame.setOnAction(event -> callback.onNewGame());

        openFile.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Open Game");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Chess Game Files", "*.ser"));
            File file = fileChooser.showOpenDialog(this.getScene().getWindow());
            if(file != null) {
                callback.onLoadGame(file);
            }
        });

        saveFile.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Game");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Chess Game Files", "*.ser"));
            File file = fileChooser.showSaveDialog(this.getScene().getWindow());
            if(file != null) {
                callback.onSaveGame(file);
            }
        });

        importFile.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Import Partial Game");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
            File file = fileChooser.showOpenDialog(this.getScene().getWindow());
            if(file != null) {
                callback.onImportGame(file);
            }
        });

        exportFile.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Export Partial Game");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
            File file = fileChooser.showSaveDialog(this.getScene().getWindow());
            if(file != null) {
                callback.onExportGame(file);
            }
        });

        learningMode.setOnAction(event -> {
            boolean isLearningMode = learningMode.isSelected();
            gameManager.setLearningMode(isLearningMode);
            System.out.println("Learning Mode: " + isLearningMode);

            showMovesItem.setDisable(!isLearningMode);
            undo.setDisable(!isLearningMode);
            redo.setDisable(!isLearningMode);

            if (!isLearningMode) {
                showMovesItem.setSelected(false);
                gameManager.setShowPossibleMoves(false);
            }

            System.out.println("Learning Mode: " + (isLearningMode ? "Enabled" : "Disabled"));
        });

        normalMode.setOnAction(event -> {
            boolean isNormalMode = normalMode.isSelected();
            if (isNormalMode) {
                gameManager.setLearningMode(false);

                // Disable learning mode features
                showMovesItem.setDisable(true);
                undo.setDisable(true);
                redo.setDisable(true);

                // Reset show moves
                showMovesItem.setSelected(false);
                gameManager.setShowPossibleMoves(false);

                System.out.println("Normal Mode: Enabled");
            }
        });

        showMovesItem.setOnAction(event -> {
            boolean showMoves = showMovesItem.isSelected();
            gameManager.setShowPossibleMoves(showMoves);
            System.out.println("Show Possible Moves: " + (showMoves ? "Enabled" : "Disabled"));
        });

        undo.setOnAction(event -> {
            System.out.println("Undo action triggered");
            gameManager.undo();
        });

        redo.setOnAction(event -> {
            System.out.println("Redo action triggered");
            gameManager.redo();
        });

        soundToggle.setOnAction(event -> {
            boolean enabled = soundToggle.isSelected();
            SoundManager.setEnabled(enabled);
            System.out.println("Sound: " + (enabled ? "Enabled" : "Disabled"));
        });

        langEN.setOnAction(e -> {
            if (langEN.isSelected())
                SoundManager.setLanguage("en");
        });

        langBR.setOnAction(e -> {
            if (langBR.isSelected())
                SoundManager.setLanguage("br");
        });

        exit.setOnAction(e -> Platform.exit());
    }

    private void update() {
        // Vazio para j+a, mas required pela estrutura MVC@PA
    }
}
