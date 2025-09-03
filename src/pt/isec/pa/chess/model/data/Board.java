package pt.isec.pa.chess.model.data;

import pt.isec.pa.chess.model.data.pieces.Piece;

import java.io.Serializable;

/**
 * Representa um tabuleiro de xadrez
 * */
public class Board implements Serializable {
    public static final long serialVersionUID = 1L;
    private Position lastDoubleStepPawnPosition;

    public static final int SIZE = 8;
    private Piece[][] grid;


    /**
     * Construtor do tabuleiro vazio
     * */
    public Board() /*Contrutor do tabuleiro vazio*/
    {
        grid = new Piece[SIZE][SIZE];
    }

    /**
     * Obtém o tamanho do tabuleiro
     * @return O tamanho do tabuleiro (sempre quadrado)
     */
    public int getBoardSize() {
        return SIZE;
    }

    /**
     * Verifica se uma posição é válida no tabuleiro
     *
     * @param column Coluna de 0 a 7
     * @param row Linha de 0 a 7
     * @return true se a posição for válida, false caso contrário
     * */
    public boolean isValidPosition(int column, int row){
        return column >= 0 && column < SIZE && row >= 0 && row < SIZE;
    }

    /**
     * Retorna a peça que se encontra em determinada posição
     * cloass private para que classes do UI nao consigam aceder
     * Acesso externo deve ser feito através de ChessGame.getPieceTextAt()
     *
     * @param column - a coluna onde procurar a peça
     * @param row - a linha onde procurar a peça
     * @return - A peça que foi encontrada ou null se a posição se encontra vazia
     */
    Piece getPiece(int column, int row){
        if(isValidPosition(column,row)){
            return grid[row][column];
        }
        return null;
    }

    /**
     * Define ou altera a posição de uma peça para uma posição específica
     * @param column Coluna onde se deve colocar a peça
     * @param row Linha onde se deve colocar a peça
     * @param piece Peça a ser colocada (ou null para limpar a posição)
     * */
    public void setPiece(int column, int row, Piece piece){
        if(isValidPosition(column,row)){
            grid[row][column] = piece;
        }
    }

    /**
     * Remove a peça da posição especificada
     *
     * @param column Coluna de onde remover a peça
     * @param row Linha de onde remover a peça
     * @return A peça a remover, ou null se não houver peça
     */
    public Piece removePiece(int column, int row){
        if(isValidPosition(column,row)){
            Piece removed = grid[row][column];
            grid[row][column] = null;
            return removed;
        }
        return null;
    }

    /**
     * Procura a posição de uma peça especifica no tabuleiro de jogo
     * para obter a posição do rei, por exemplo: int[] pos = findPiecePosition(King.class, Color.WHITE);
     * pieceClass é a classe da peça que queremos procurar (p.e: King.class
     * color é para representar a cor da peça procurada)
     *
     * @param pieceClass A classe da peça a procurar (ex: King.class)
     * @param color A cor da peça a procurar
     * @return A posição da peça, ou null se não for encontrada
     * */
    public Position findPiecePosition(Class<? extends Piece> pieceClass, Color color){
        for(int row = 0; row < SIZE; row++){
            for(int col = 0; col < SIZE; col++){
                Piece piece = grid[row][col];
                if(piece != null && pieceClass.isInstance(piece) && piece.getColor() == color){
                    return new Position(col, row);
                }
            }
        }
        return null;
    }

    /**
     * Reconstroi as referencias ao tabuleiro em todas as peças
     * Necessario apos deserialização
     */
    public void reconnectPieces(){
        for(int row = 0; row < SIZE; row++){
            for(int col = 0; col < SIZE; col++){
                Piece piece = grid[row][col];
                if(piece != null){
                    piece.setBoard(this);
                }
            }
        }
    }

    /**
     * Função que coloca a informação do Board em formato de String
     *
     * @return - String que contem toda a disposição do tabuleiro
     */
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("\t");

        for(int col = 0; col < SIZE; col++){
            sb.append((char)('a' + col)).append("\t");
        }
        sb.append("\n");

        for(int row = SIZE-1; row >= 0; row--){
            sb.append(row + 1).append("\t");
            for(int col = 0; col < SIZE; col++){
                Piece piece = grid[row][col];
                sb.append(piece != null ? piece : "-").append("\t");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public Position getLastDoubleStepPawnPosition() {
        return lastDoubleStepPawnPosition;
    }

    public void setLastDoubleStepPawnPosition(Position pos) {
        this.lastDoubleStepPawnPosition = pos;
    }

    /**
     * Obtém a peça na posição especificada (método para uso pelas classes de peças)
     *
     * @param column A coluna onde procurar a peça
     * @param row A linha onde procurar a peça
     * @return A peça que foi encontrada ou null se a posição se encontra vazia
     */
    public Piece getPieceAt(int column, int row) {
        // TODO: No futuro (Stage 3+), refatorar para que as peças não tenham acesso direto ao tabuleiro.
        // Implementar um sistema onde o tabuleiro calcula os movimentos possíveis para cada peça,
        // seguindo o princípio "Tell, Don't Ask". Isto melhoraria a encapsulação e reduziria o acoplamento
        // entre as classes Piece e Board.

        return getPiece(column, row);
    }

    public Piece getPieceAt(Position pos) {
        return getPiece(pos.getColumn(), pos.getRow());
    }
}