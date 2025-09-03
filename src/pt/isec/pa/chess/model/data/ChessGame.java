package pt.isec.pa.chess.model.data;

import pt.isec.pa.chess.model.data.pieces.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa um jogo de xadrez
 * Implementa o padrão Facade para esconder a complexidade interna
 */
public class ChessGame implements Serializable{
    private static final long serialVersionUID = 1L;

    private Board board;
    private Player playerWhite;
    private Player playerBlack;
    private Color currentTurn;
    private boolean isGameOver;
    private Player winner;

    /**
     * Cria um novo jogo de xadrez com os jogadores fornecidos
     *
     * @param playerWhite O jogador branco
     * @param playerBlack O jogador preto
     * */
    public ChessGame(Player playerWhite, Player playerBlack){
        this.playerWhite = playerWhite;
        this.playerBlack = playerBlack;
        this.board = new Board();
        //O inicio do jogo é sempre das peças brancas
        this.currentTurn = Color.WHITE;
        this.isGameOver = false;
        this.winner = null;
    }

    //Getters e setters
    public Board getBoard(){
        return board;
    }
    public Player getPlayerWhite(){
        return playerWhite;
    }
    public Player getPlayerBlack(){
        return playerBlack;
    }
    public String getWhitePlayerName(){return playerWhite.getName();}
    public String getBlackPlayerName(){return playerBlack.getName();}
    public String getCurrentPlayerName(){return (currentTurn == Color.WHITE ? playerWhite.getName() : playerBlack.getName());}
    public Color getCurrentTurn(){
        return currentTurn;
    }
    public void setCurrentTurn(Color currentTurn){
        this.currentTurn = currentTurn;
    }
    public boolean isGameOver(){
        return isGameOver;
    }
    public void setGameOver(boolean gameOver){
        isGameOver = gameOver;
    }

    /**
     * Obtém o tamanho do tabuleiro
     * @return O tamanho do tabuleiro
     */
    public int getBoardSize()
    {
        return board.getBoardSize();
    }

    public String getWinner(){
        if(!isGameOver){
            return null;
        }

        return winner.getName();
    }

    /**
     * Obtém a representação textual da peça na posição especificada
     *
     * @param pos A posição a verificar
     * @return A representação textual da peça, ou "-" se vazia
     */
    public String getPieceTextAt(Position pos){
        Piece piece = board.getPiece(pos.getColumn(), pos.getRow());
        return piece != null ? piece.getTextRepresentation() : "-";
    }

    /**
     * Obtém todos os movimentos possíveis para uma peça especificada
     *
     * @param position A posição da peça
     * @return Uma lista de posições que representa as jogadas possíveis
     * */
    public List<Position> getPossibleMoves(Position position){
        Piece piece = board.getPiece(position.getColumn(), position.getRow());

        if(piece == null || piece.getColor() != currentTurn){
            return new ArrayList<>();
        }

        return piece.getPossibleMoves();
    }

    /**
     * Configura um novo jogo de xadrez com todas as peças nas suas posições iniciais
     * */
    public void startNewGame(){
        board = new Board();
        currentTurn = Color.WHITE;
        isGameOver = false;
        winner = null;

        //Peças Brancas
        board.setPiece(0, 0, PieceFactory.createPiece(PieceType.ROOK, board, Color.WHITE, 0, 0));
        board.setPiece(1, 0, PieceFactory.createPiece(PieceType.KNIGHT, board, Color.WHITE, 1, 0));
        board.setPiece(2, 0, PieceFactory.createPiece(PieceType.BISHOP, board, Color.WHITE, 2, 0));
        board.setPiece(3, 0, PieceFactory.createPiece(PieceType.QUEEN, board, Color.WHITE, 3, 0));
        board.setPiece(4, 0, PieceFactory.createPiece(PieceType.KING, board, Color.WHITE, 4, 0));
        board.setPiece(5, 0, PieceFactory.createPiece(PieceType.BISHOP, board, Color.WHITE, 5, 0));
        board.setPiece(6, 0, PieceFactory.createPiece(PieceType.KNIGHT, board, Color.WHITE, 6, 0));
        board.setPiece(7, 0, PieceFactory.createPiece(PieceType.ROOK, board, Color.WHITE, 7, 0));

        for (int i = 0; i<Board.SIZE; i++){
            board.setPiece(i,1,PieceFactory.createPiece(PieceType.PAWN, board, Color.WHITE, i, 1));
        }

        //Peças Pretas
        board.setPiece(0, 7, PieceFactory.createPiece(PieceType.ROOK, board, Color.BLACK, 0, 7));
        board.setPiece(1, 7, PieceFactory.createPiece(PieceType.KNIGHT, board, Color.BLACK, 1, 7));
        board.setPiece(2, 7, PieceFactory.createPiece(PieceType.BISHOP, board, Color.BLACK, 2, 7));
        board.setPiece(3, 7, PieceFactory.createPiece(PieceType.QUEEN, board, Color.BLACK, 3, 7));
        board.setPiece(4, 7, PieceFactory.createPiece(PieceType.KING, board, Color.BLACK, 4, 7));
        board.setPiece(5, 7, PieceFactory.createPiece(PieceType.BISHOP, board, Color.BLACK, 5, 7));
        board.setPiece(6, 7, PieceFactory.createPiece(PieceType.KNIGHT, board, Color.BLACK, 6, 7));
        board.setPiece(7, 7, PieceFactory.createPiece(PieceType.ROOK, board, Color.BLACK, 7, 7));

        for (int i = 0; i<Board.SIZE; i++){
            board.setPiece(i,6,PieceFactory.createPiece(PieceType.PAWN, board, Color.BLACK, i, 6));
        }
    }

    /**
     * Move uma peça de uma posição para a outra
     *
     * @param fromPosition A posição de origem
     * @param toPosition A posição de destino
     * @return true se o movimento for bem sucedido, false caso contrário
     * */
    public boolean movePiece(Position fromPosition, Position toPosition){
        return movePiece(fromPosition.getRow(), fromPosition.getColumn(), toPosition.getRow(), toPosition.getColumn());
    }

    /**
     * Move uma peça de uma posição para outra
     *
     * @param fromRow A linha de origem
     * @param fromCol A coluna de origem
     * @param toRow A linha de destino
     * @param toCol A coluna de destino
     * @return True se o movimento foi bem-sucedido, false caso contrário
     */
    public boolean movePiece(int fromRow, int fromCol, int toRow, int toCol){
        //Verifica se o movimento é valido
        if(!board.isValidPosition(fromCol, fromRow) || !board.isValidPosition(toCol, toRow)){
            return false;
        }

        //verifica se existe alguma peça na posição e se é da cor do jogador a jogar
        Piece piece = board.getPiece(fromCol, fromRow);
        if(piece == null || piece.getColor() != currentTurn){
            return false;
        }

        //CASO ESPECIAL: roque (rei se move duas colunas na mesma fileira)
        if (piece instanceof King && fromRow == toRow && Math.abs(toCol - fromCol) == 2) {
            // Descobre em qual torre queremos rocar: se toCol > fromCol, é roque pequeno; senão, roque grande
            int rookCol = (toCol > fromCol) ? 7 : 0;
            Position kingPos = new Position(fromCol, fromRow);
            Position rookPos = new Position(rookCol, fromRow);
            // Tenta executar o roque. Se for bem-sucedido, troca o turno e retorna true
            if (castle(kingPos, rookPos)) {
                return true;
            }
            // Se tiver falhado a validação interna do castle(...), cai no retorno false abaixo
            return false;
        }

        List<Position> possibleMoves = piece.getPossibleMoves();
        boolean isValidMove = possibleMoves.stream().anyMatch(pos -> pos.getColumn() == toCol && pos.getRow() == toRow);

        if(!isValidMove){
            return false;
        }
        if (isMoveLeavingKingInCheck(fromRow, fromCol, toRow, toCol)){
            return false;
        }


        // --- EN PASSANT ---Add commentMore actions
        if (piece instanceof Pawn) {
            // Se for um movimento de duas casas, regista a posição
            if (Math.abs(toRow - fromRow) == 2) {
                board.setLastDoubleStepPawnPosition(new Position(fromCol, toRow));
            } else {
                board.setLastDoubleStepPawnPosition(null);
            }

            // Captura En Passant
            if (fromCol != toCol && board.getPiece(toCol, toRow) == null) {
                // Peão moveu na diagonal para uma casa vazia: En Passant
                int capturedPawnRow = (piece.getColor() == Color.WHITE) ? toRow - 1 : toRow + 1;
                board.removePiece(toCol, capturedPawnRow);
            }
        } else {
            board.setLastDoubleStepPawnPosition(null);
        }

        //Executa movimento
        board.removePiece(fromCol, fromRow);
        Piece captured = board.getPiece(toCol, toRow); //peça capturada
        board.removePiece(toCol, toRow); //remove a peça que foi capturada
        piece.moveTo(toCol, toRow);
        board.setPiece(toCol, toRow, piece);


        //troca o turno
        currentTurn =(currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;

        //Verifica se o rei adversário está em checkmate
        if(isCheckmate(currentTurn)){
            isGameOver = true;
            winner = (currentTurn == Color.WHITE) ? playerBlack : playerWhite;
        }

        return true;
    }

    /**
     * Método interno que valida e executa o roque (pequeno ou grande).
     * Retorna true se o roque for executado com sucesso, false caso contrário.
     */
    private boolean castle(Position kingPos, Position rookPos) {
        int row = kingPos.getRow();
        int fromCol = kingPos.getColumn();
        int rookCol = rookPos.getColumn();

        Piece king = board.getPiece(fromCol, row);
        Piece rook = board.getPiece(rookCol, row);

        // 1) Checa se realmente temos King e Rook nas posições dadas
        if (!(king instanceof King) || !(rook instanceof Rook)) {
            return false;
        }
        // 2) Checa se ambos pertencem ao jogador atual
        if (king.getColor() != currentTurn || rook.getColor() != currentTurn) {
            return false;
        }
        // 3) Nem o rei nem a torre podem ter se movido antes
        if (((King) king).hasMoved() || ((Rook) rook).hasMoved()) {
            return false;
        }
        // 4) Rei não pode estar em cheque imediatamente antes do roque
        if (isKingInCheck(currentTurn)) {
            return false;
        }

        // 5) Determina se é roque pequeno (caso o rook esteja à direita) ou grande
        boolean smallCastle = (rookCol > fromCol);
        int direction = smallCastle ? +1 : -1;
        int step1 = fromCol + direction;      // casa que o rei atravessa
        int step2 = fromCol + 2 * direction;  // casa de destino final do rei

        // 6) As casas entre rei e torre devem estar livres
        if (board.getPiece(step1, row) != null ||
                board.getPiece(step2, row) != null) {
            return false;
        }
        // No roque grande, ainda há a casa (fromCol -1) que precisa estar livre
        if (!smallCastle && board.getPiece(fromCol - 1, row) != null) {
            return false;
        }

        // 7) Nem o rei nem qualquer casa por onde ele passe pode colocá-lo em cheque
        //    Verificamos: rei sai de fromCol → vai para step1 → vai para step2
        //    Se qualquer uma dessas “passagens” deixa o rei em cheque, o roque é inválido.
        for (int c : new int[]{ fromCol, step1, step2 }) {
            if (isMoveLeavingKingInCheck(row, fromCol, row, c)) {
                return false;
            }
        }

        // 8) Agora sim, executa o roque:
        // 8.1) remove rei da posição antiga e coloca na posição step2
        board.removePiece(fromCol, row);
        king.moveTo(step2, row);
        board.setPiece(step2, row, king);

        // 8.2) remove torre da posição antiga e coloca imediatamente à esquerda (roque pequeno)
        //      ou à direita (roque grande) do novo rei
        board.removePiece(rookCol, row);
        int newRookCol = smallCastle ? (step2 - 1) : (step2 + 1);
        rook.moveTo(newRookCol, row);
        board.setPiece(newRookCol, row, rook);

        // 9) Marca rei e torre como “já movidos” (para evitar futuros roques)
        ((King) king).setHasMoved(true);
        ((Rook) rook).setHasMoved(true);

        // 10) Troca turno
        currentTurn = (currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;

        // 11) Verifica se, após o roque, o oponente ficou em checkmate
        Color nextTurn = currentTurn;
        if (isCheckmate(nextTurn)) {
            isGameOver = true;
            winner = (nextTurn == Color.WHITE) ? playerBlack : playerWhite;
        }

        return true;
    }

    /**
     * Verifica se o rei da cor especificada está em xeque-mate
     *
     * @param color A cor a verificar
     * @return True se o rei está em xeque-mate, false caso contrário
     */
    public boolean isCheckmate(Color color){
        if(!isKingInCheck(color))
            return false;

        //Tentar todas as jogadas de todas as peças dessa cor
        for(int row = 0; row<Board.SIZE; row++){
            for(int col = 0; col<Board.SIZE; col++){
                Piece piece = board.getPiece(col, row);
                if(piece != null && piece.getColor() == color){
                    List<Position> moves = piece.getPossibleMoves();
                    for(Position move : moves){
                        //Guarda estado atual
                        int moveCol = move.getColumn();
                        int moveRow = move.getRow();
                        Piece target = board.getPiece(moveCol, moveRow);
                        int oldCol = piece.getColumn();
                        int oldRow = piece.getRow();

                        //Fazer jogada "hipotética"
                        board.removePiece(oldCol, oldRow);
                        piece.moveTo(moveCol, moveRow);
                        board.setPiece(moveCol, moveRow, piece);

                        boolean stillInCheck = isKingInCheck(color);

                        //Desfazer jogada hipotética
                        board.removePiece(moveCol, moveRow);
                        piece.moveTo(oldCol, oldRow);
                        board.setPiece(oldCol, oldRow, piece);
                        if(target != null)
                            board.setPiece(moveCol,moveRow, target);

                        //Se existir pelo menos uma jogada possivel para tirar o check
                        if(!stillInCheck)
                            return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Verifica se o rei da cor especificada está em xeque
     *
     * @param color A cor a verificar
     * @return True se o rei está em xeque, false caso contrário
     */
    public boolean isKingInCheck(Color color) {
        Position kingPos = board.findPiecePosition(King.class, color);
        if(kingPos == null)
            return true;

        int kingRow = kingPos.getRow();
        int kingCol = kingPos.getColumn();

        Color opponentColor = (color == Color.WHITE) ? Color.BLACK : Color.WHITE;

        for(int row = 0; row<Board.SIZE; row++){
            for(int col = 0; col<Board.SIZE; col++){
                Piece piece = board.getPiece(col, row);
                if(piece != null && piece.getColor() == opponentColor){
                    for(Position move : piece.getPossibleMoves()){
                        if(move.getColumn() == kingCol && move.getRow() == kingRow){
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Verificar se o rei fica em xeque após o movimento
     *
     * @param fromRow A linha de origem
     * @param fromCol A coluna de origem
     * @param toRow A linha de destino
     * @param toCol A coluna de destino
     * @return true se o movimento deixa o rei em xeque, false caso contrário
     *
     */

    public boolean isMoveLeavingKingInCheck(int fromRow, int fromCol, int toRow, int toCol) {
        Piece piece = board.getPiece(fromCol, fromRow);
        if (piece == null || piece.getColor() != currentTurn) {
            return false;
        }

        //Executa movimento
        board.removePiece(fromCol, fromRow);
        Piece captured = board.getPiece(toCol, toRow); //peça capturada
        board.removePiece(toCol, toRow); //remove a peça que foi capturada
        piece.moveTo(toCol, toRow);
        board.setPiece(toCol, toRow, piece);

        boolean isInCheck = isKingInCheck(currentTurn);

        //Desfaz o movimento
        board.removePiece(toCol, toRow);
        piece.moveTo(fromCol, fromRow);
        board.setPiece(fromCol, fromRow, piece);
        if (captured != null)
            board.setPiece(toCol, toRow, captured);

        return isInCheck;
    }

    /**
     * Obtém a representação textual da peça na posição especificada
     *
     * @param pos A posição a verificar
     * @return A representação textual da peça, ou string vazia se vazia
     */
    public String getPieceAt(Position pos) {
        Piece piece = board.getPiece(pos.getColumn(), pos.getRow());
        return piece != null ? piece.getTextRepresentation() : "";
    }

    /**
     * Exporta o estado atual do jogo para uma String
     *
     * @return Uma String que representa o estado atual do jogo
     */
    private String exportPartialGame() {
        StringBuilder sb = new StringBuilder();
        sb.append(currentTurn).append(",\n");

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Piece piece = board.getPiece(col, row);
                if (piece != null) {
                    sb.append(piece.getTextRepresentation()).append(",");
                }
            }
        }

        if (!sb.isEmpty() && sb.charAt(sb.length() - 1) == ',') {
            sb.deleteCharAt(sb.length() - 1);
        }

        return sb.toString();
    }

    /**
     * Importa um estado de jogo a partir de uma String
     *
     * @param filePath Path para o ficheiro que contem o estado do jogo
     * @throws IOException se houver um erro a ler o ficheiro
     * @throws IllegalArgumentException se os dados forem inválidos
     * */
    private void importPartialGame(String filePath) throws IOException {
        StringBuilder sb = new StringBuilder();
        try(BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }

        String data = sb.toString();
        if (data == null || data.isBlank()) {
            throw new IllegalArgumentException("Dados inválidos para importação");
        }

        String[] parts = data.split(",", 2);
        if (parts.length < 2) {
            throw new IllegalArgumentException("Formato inválido.");
        }

        this.currentTurn = Color.valueOf(parts[0].trim());
        this.board = new Board();
        this.isGameOver = false;
        this.winner = null;

        String[] pieceTexts = parts[1].split(",");
        for (String pieceText : pieceTexts) {
            pieceText = pieceText.trim();
            if (pieceText.isEmpty()) {
                continue;
            }

            Piece piece = PieceFactory.createPieceFromText(board, pieceText);
            board.setPiece(piece.getColumn(), piece.getRow(), piece);
        }
    }

    /**
     * Guarda o estado parcial do jogo num ficheiro
     *
     * @param fileName nome do ficheiro onde gravar
     * @throws IOException se houver um erro ao escrevr no ficheiro
     */
    public void savePartialToFile(String fileName) throws IOException {
        try(PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            out.println(exportPartialGame());
        }
    }

    /**
     * Carrega um estado parcial do jogo a partir de um ficheiro
     * */
    public void loadPartialFromFile(String fileName) throws IOException {
        importPartialGame(fileName);
    }

    /**
     * Recpmecta as referências do tabuleiro após deserialização
     */
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();

        if (board == null) {
            board.reconnectPieces();
        }
    }

    public void promotePawn(int col, int row, PieceType newType) {
        Piece oldPiece = board.getPiece(col, row);
        if(!(oldPiece instanceof Pawn)){
            //Caso nao seja um peão, ignoramos
            return;
        }
        Color color = oldPiece.getColor();
        //Remove o peao antigo
        board.removePiece(col, row);
        //Cria a nova peça via PieceFactory e coloca no tabuleito
        Piece promoted = PieceFactory.createPiece(newType, board, color, col, row);
        board.setPiece(col, row, promoted);
    }

    public void setWinner(Player winner) {
        this.winner = winner;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("\ta  b  c  d  e  f  g  h\n");
        sb.append("\t------------------------\n");

        for (int row = Board.SIZE - 1; row >= 0; row--) {
            sb.append(row + 1).append(" |");
            for (int col = 0; col < Board.SIZE; col++) {
                Piece piece = board.getPiece(col, row);
                if (piece != null)
                    sb.append(" ").append(piece).append(" ");
                else
                    sb.append(" . ");
            }
            sb.append("| ").append(row + 1).append("\n");
        }

        sb.append("\t------------------------\n");
        sb.append("\ta  b  c  d  e  f  g  h\n");

        return sb.toString();
    }

}
