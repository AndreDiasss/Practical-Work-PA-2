package pt.isec.pa.chess.ui.gui.callbacks;

import java.io.File;

/**
 * Interface para os callbacks na aplicação de xadrez
 */
public interface MenuCallback {
    void onNewGame();
    void onLoadGame(File file);
    void onSaveGame(File file);
    void onImportGame(File file);
    void onExportGame(File file);
}
