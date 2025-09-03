package pt.isec.pa.chess.model;

import javafx.geometry.Pos;
import pt.isec.pa.chess.model.command.CommandManager;
import pt.isec.pa.chess.model.command.MoveCommand;
import pt.isec.pa.chess.model.data.*;
import pt.isec.pa.chess.model.data.pieces.*;
import pt.isec.pa.chess.ui.gui.SoundManager;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import java.io.IOException;
import java.util.List;


/**
 * Classe Facade para gerir acesso a ChessGame
 * Age como o componente model na arquitetura MVC@PA
 * */
public class ChessGameManager {
    public static final String PROPERTY_GAME_STATE = "gameState";
    public static final String PROPERTY_BOARD_STATE = "boardState";
    public static final String PROPERTY_CURRENT_PLAYER = "currentPlayer";
    public static final String PROPERTY_GAME_OVER = "gameOver";
    public static final String PROPERTY_NEW_GAME = "newGame";
    public static final String PROPERTY_WINNER = "winner";

    private ChessGame game;
    private PropertyChangeSupport pcs ;
    private ModelLog log;
    private final CommandManager commandManager = new CommandManager();
    private boolean learningMode = false;
    private boolean showPossibleMoves = false;

    /**
     * Construtor com nomes de jogador default
     * */
    public ChessGameManager(){
        pcs = new PropertyChangeSupport(this);
        log = ModelLog.getInstance();
        createNewGame();
        log.addLog(ModelLog.LogLevel.INFO, "ChessGameManager iniciado");
    }

    /**
     * Cria um novo jogo
     * */
    public void createNewGame(){
        Player white = new Player(Color.WHITE);
        Player black = new Player(Color.BLACK);
        game = new ChessGame(white, black);
        game.startNewGame();
        log.addLog(ModelLog.LogLevel.INFO, "Novo jogo criado com nomes default");
    }

    /**
     * Cria um novo jogo com nomes de jogadores específicos
     * @param whitePlayerName Nome do jogador com peças brancas
     * @param blackPlayerName Nome do jogador com peças pretas
     * */
    public void createNewGame(String whitePlayerName, String blackPlayerName){
        Player white = new Player(Color.WHITE, whitePlayerName);
        Player black = new Player(Color.BLACK, blackPlayerName);
        game = new ChessGame(white, black);
        game.startNewGame();
        log.addLog(ModelLog.LogLevel.INFO, "Novo jogo criado. White: " + whitePlayerName + ", Black: " + blackPlayerName);
        pcs.firePropertyChange(PROPERTY_GAME_STATE, null, game);
    }

    /**
     * Getters & Setters
     * */
    public String getCurrentPlayerName(){
        return game.getCurrentTurn() == Color.WHITE ? game.getWhitePlayerName() : game.getBlackPlayerName();
    }

    public String getWhitePlayerName(){
        return game.getWhitePlayerName();
    }

    public String getBlackPlayerName(){
        return game.getBlackPlayerName();
    }

    /**
     * Obtém a representação textual de uma peça numa posição específica
     *
     * @param pos Posição da peça
     * @return Representação textual (string) da peça, ou uma string vazia se não houver peça nesta posição
     * */
    public String getPieceAt(Position pos){
        return game.getPieceAt(pos);
    }
    /**
     * Obtém uma lista de movimentos possíveis para as peças numa posição específica
     * @param pos Posição da peça
     * @return Lista de posições para onde é possível mover uma peça
     * */
    public List<Position> getPossibleMoves(Position pos){
        return game.getPossibleMoves(pos);
    }

    /**
     * Move uma peça de uma posição para a outra
     *
     * @param fromPosition A posição inicial
     * @param toPosition A posição de destino
     * @return true se o movimento for bem sucedido, falso caso contrário
     * */
    public boolean movePiece(Position fromPosition, Position toPosition){
        boolean success;

        if (learningMode) {
            commandManager.executeCommand(new MoveCommand(game, fromPosition, toPosition));
            success = true;
        } else {
            success = game.movePiece(fromPosition, toPosition);
        }

        if (success) {
            Piece movedPiece = game.getBoard().getPieceAt(toPosition.getColumn(), toPosition.getRow());
            if (movedPiece != null) {
                boolean captured = false; // You can improve this logic later
                boolean check = game.isKingInCheck(game.getCurrentTurn());

                SoundManager.playMoveDescription(
                        movedPiece.getClass().getSimpleName().toUpperCase(),
                        fromPosition.toString(),
                        toPosition.toString(),
                        captured,
                        check
                );
            }

            log.addLog(ModelLog.LogLevel.INFO, "Peça movida de " + fromPosition + " para " + toPosition);
            pcs.firePropertyChange(PROPERTY_BOARD_STATE, null, game);

            if(game.isGameOver()){
                log.addLog(ModelLog.LogLevel.INFO, "Jogo acabou! Vencedor: " + game.getWinner());
            }
        }
        else
        {
            log.addLog(ModelLog.LogLevel.WARNING, "Movimento inválido: " + fromPosition + " - " + toPosition);
        }
        return success;
    }

    /**
     * Verfica se o jogo já acabou
     * @return true se o jogo acabou, falso caso contrário
     * */
    public boolean isGameOver(){
        return game.isGameOver();
    }

    /**
     * Obtém o turno atual
     * @return A cor do jogador atual
     * */
    public Color getCurrentTurn(){
        return game.getCurrentTurn();
    }

    public String getWinner(){
        return game.getWinner();
    }

    /**
     * Obtém o tamanho do tabuleiro
     * @return O tamanho do tabuleiro
     */
    public int getBoardSize() {
        return game.getBoardSize();
    }

    /**
     * Guarda o jogo atual num ficheiro com recurso a serialização
     * @param fileName O nome do ficheiro odne guardar
     * @throws IOException Se houver um erro ao escrever no ficheiro
     * */
    public void saveGame(String fileName) throws IOException{
        try {
            ChessGameSerialization.serialize(game, fileName);
            log.addLog(ModelLog.LogLevel.INFO, "Jogo guardado no ficheiro: " + fileName);
        } catch (IOException e) {
            log.addLog(ModelLog.LogLevel.ERROR, "Erro ao guardar o jogo: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Carrega um jogo de um ficheiro serializado
     * @param fileName O nome do ficheiro para carregar
     * @throws IOException Se houver erro ao ler o ficheiro
     * @throws ClassNotFoundException Se o formato do ficheiro for inválido
     * */
    public void loadGame(String fileName) throws IOException, ClassNotFoundException{
        try {
            ChessGame oldGame = game;
            game = ChessGameSerialization.deserialize(fileName);
            log.addLog(ModelLog.LogLevel.INFO, "Jogo carregado do ficheiro: " + fileName);
            pcs.firePropertyChange(PROPERTY_GAME_STATE, oldGame, game);
        } catch (IOException | ClassNotFoundException e) {
            log.addLog(ModelLog.LogLevel.ERROR, "Erro ao carregar ao jogo: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Exporta o estado do jogo atual para um ficheiro de texto
     * @param fileName O nome do ficheiro para onde exportar
     * @throws IOException Se houver um erro a escrever para o ficheiro
     * */
    public void exportPartialGame(String fileName) throws IOException{
        try {
            game.savePartialToFile(fileName);
            log.addLog(ModelLog.LogLevel.INFO, "Partial game exportado para: " + fileName);
        } catch (IOException e) {
            log.addLog(ModelLog.LogLevel.ERROR, "Erro ao exportar o jogo: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Importa um estado de jogo de um ficheiro de texto
     * @param fileName O nome do ficheiro para importar
     * @throws IOException Se houver um erro a ler o ficheiro
     * */
    public void importPartialGame(String fileName) throws IOException{
        try {
            if(game == null) {
                createNewGame();
            }
            game.loadPartialFromFile(fileName);
            log.addLog(ModelLog.LogLevel.INFO, "Partial game importado do ficheiro: " + fileName);  // Add this logging call
            pcs.firePropertyChange(PROPERTY_GAME_STATE, null, game);
        } catch (IOException e) {
            log.addLog(ModelLog.LogLevel.ERROR, "Falha ao importar o jogo: " + e.getMessage());  // Add this logging call
            throw e;
        }
    }

    public boolean isLearningMode() {
        return learningMode;
    }
    public void setLearningMode(boolean learningMode) {
        this.learningMode = learningMode;
    }

    public boolean isShowPossibleMoves() {
        return showPossibleMoves;
    }
    public void setShowPossibleMoves(boolean showPossibleMoves) {
        this.showPossibleMoves = showPossibleMoves;
        pcs.firePropertyChange("showPossibleMoves", null, showPossibleMoves);
    }

    public void undo() {
        if (learningMode) {
            commandManager.undo();
            pcs.firePropertyChange(PROPERTY_BOARD_STATE, null, game);
            log.addLog(ModelLog.LogLevel.INFO, "Movimento desfeito");
        }
    }

    public void redo() {
        if (learningMode) {
            commandManager.redo();
            pcs.firePropertyChange(PROPERTY_BOARD_STATE, null, game);
            log.addLog(ModelLog.LogLevel.INFO, "Movimento refeito");
        }
    }

    /**
     * Retorna uma string que representa o tabuleiro de xadrez
     * @return Representação do tabuleiro de xadrez em String
     * */
    @Override
    public String toString(){
        return game.toString();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener)
    {
        pcs.addPropertyChangeListener(propertyName, listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    public void promotePawn (Position pos, PieceType newType){
        game.promotePawn(pos.getColumn(), pos.getRow(), newType);
        pcs.firePropertyChange(PROPERTY_BOARD_STATE, null, game);
        log.addLog(ModelLog.LogLevel.INFO, "Peão promovido em " + pos + " para " + newType);
    }

    public boolean castle (Position kingPos, Position rookPos){
        Color turn = game.getCurrentTurn();
        Piece king = game.getBoard().getPieceAt(kingPos.getColumn(), kingPos.getRow());
        Piece rook = game.getBoard().getPieceAt(rookPos.getColumn(), rookPos.getRow());

        if(!(king instanceof King) || !(rook instanceof Rook)){
            return false;
        }
        if(king.getColor() != getCurrentTurn() || rook.getColor() != getCurrentTurn()){
            return false;
        }
        if(((King)king).hasMoved() || ((Rook)rook).hasMoved()){
            return false;
        }
        if(game.isKingInCheck(getCurrentTurn()))
            return false;

        int fromCol = kingPos.getColumn();
        int row = kingPos.getRow();
        int rookCol = rookPos.getColumn();
        boolean smallCastle = (rookCol > fromCol); //Torre À direita -> roque pequeno
        int direction = smallCastle ? +1 : -1;

        int step1 = fromCol + direction;
        int step2 = fromCol + 2 * direction;

        if(game.getBoard().getPieceAt(step1,row) != null || game.getBoard().getPieceAt(step2,row) != null)
        return false;

        if(!smallCastle && game.getBoard().getPieceAt(fromCol -1, row) != null){
            return false;
        }
        for(int c : new int[]{fromCol, step1, step2}){
            if(game.isMoveLeavingKingInCheck(kingPos.getRow(), kingPos.getColumn(),row, c)){
                return false;
            }
        }
        game.getBoard().removePiece(fromCol, row);
        king.moveTo(step2,row);
        game.getBoard().setPiece(step2,row,king);

        game.getBoard().removePiece(rookCol, row);
        int newRookCol = smallCastle ? (step2 -1) : (step2 + 1);
        rook.moveTo(newRookCol, row);
        game.getBoard().setPiece(newRookCol,row,rook);

        game.setCurrentTurn(turn == Color.WHITE ? Color.BLACK : Color.WHITE);

        // 11) Verificar se, após este roque, caiu em checkmate
        Color nextTurn = game.getCurrentTurn();
        if (game.isCheckmate(nextTurn)) {
            game.setGameOver(true);
            // quem não está no next acabou de mover, então é o vencedor
            game.setWinner(nextTurn == Color.WHITE ? game.getPlayerBlack() : game.getPlayerWhite());
        }
        return true;
    }



}
