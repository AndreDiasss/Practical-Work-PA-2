package pt.isec.pa.chess.model.data.pieces;

import pt.isec.pa.chess.model.data.Board;
import pt.isec.pa.chess.model.data.Color;
import pt.isec.pa.chess.model.data.Position;

import java.io.Serializable;
import java.util.List;

/**
 * ⚠ AVISO:
 * Esta classe guarda a sua própria coluna e linha, mas o tabuleiro (Board) também controla as posições.
 * É CRÍTICO que estas duas fontes de informação estejam sempre sincronizadas.

 * NÃO alterar diretamente os valores de column e row.
 * Usar SEMPRE o método moveTo(...) para mover a peça,
 * e o método Board.setPiece(...) para a colocar no tabuleiro.

 * Será feita uma refatoração para remover esta duplicação numa fase futura do projeto.
 */

public abstract class Piece implements Serializable
{
    //Variáveis
    protected final Color color; //Color.WHITE ou Color.BLACK
    // TODO: Remover a duplicação da posição da peça numa fase posterior (Stage 3+)
    Position position;
    protected boolean hasMoved;
    protected transient Board board; //referência para o board onde a peça se encontra


    /**
     * Construtor de peça de xadrez
     *
     * @param board O Tabuleiro de xadrez
     * @param color A cor da peça Color.WHITE ou Color.BLACK
     * @param column A coluna (de 0 a 7, correspondente a A a H)
     * @param row A linha (de 0 a 7, correspondente a 1-8)
     */
    public Piece(Board board, Color color, int column, int row)
    {
        this.board = board;
        this.color = color;
        this.position = new Position(column, row);
        this.hasMoved = false;
    }


    //Getters
    public Color getColor()
    {
        return color;
    }

    public int getColumn()
    {
        return position.getColumn();
    }

    public int getRow()
    {
        return position.getRow();
    }

    public Position getPosition(){ return position; }

    public boolean hasMoved()
    {
        return hasMoved;
    }

    public void setMoved(boolean hasMoved)
    {
        this.hasMoved = hasMoved;
    }

    /**
     * Define o tabuleiro associado a esta peça
     * Necessário para reconstruir a relação após deserialização
     *
     * @param board O tabuleiro para associar
     * */
    public void setBoard(Board board)
    {
        this.board = board;
    }

    /**
     * Move a peça para outra posição
     *
     * @param column A coluna nova
     * @param row A linha nova
     */
    public void moveTo(int column, int row)
    {
        this.position = new Position(column, row);
        this.hasMoved = true;
    }

    /**
     * Move a peça para outra posição
     *
     * @param pos Nova posição
     */
    public void moveTo(Position pos)
    {
        this.position = pos;
        this.hasMoved = true;
    }

    /**
     * Obtém a representação de texto da peça
     * Segue o formato <Piece><Column><Row>[*]
     *
     * @return String representação de texto da peça
     */
    public String getTextRepresentation()
    {
        String pieceLetter = getPieceLetter();

        char columnChar = (char) ('a'+ position.getColumn());
        int rowNumber = position.getRow() + 1;

        //adicionar asterisco casa a peça ainda não se tenha movido (apenas para King e Rook)
        String asterisk = (this instanceof King || this instanceof Rook) && !hasMoved ? "*" : "";

        return pieceLetter+columnChar+rowNumber+asterisk;
    }

    /**
     * Obtém a letra que representa a peça
     * Maiúscula para peça branca, minúscula para peça preta
     *
     * @return Letra que representa a peça
     */
    protected abstract String getPieceLetter();

    public abstract PieceType getType();

    /**
     * Obtém uma lista de posições para onde a peça pode mover
     *
     * @return lista de posições válidas como arrays int[2](coluna,linha)
     */
    public abstract List<Position> getPossibleMoves();


    /**
     * @return String representando a peça.
     */
    @Override
    public String toString() {
        return getPieceLetter();
    }
}
