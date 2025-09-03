package pt.isec.pa.chess.model.data.pieces;

import pt.isec.pa.chess.model.data.Board;
import pt.isec.pa.chess.model.data.Color;
import pt.isec.pa.chess.model.data.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa uma peça Rook (Torre)
 */
public class Rook extends Piece
{
    private boolean hasMoved = false;

    /**
     * Construtor
     *
     * @param board O Tabuleiro de xadrez
     * @param color A cor da peça Color.WHITE ou Color.BLACK
     * @param column A coluna (de 0 a 7, correspondente a A a H)
     * @param row A linha (de 0 a 7, correspondente a 1-8)
     */
    public Rook(Board board, Color color, int column, int row)
    {
        super(board, color, column, row);
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    @Override
    protected String getPieceLetter()
    {
        return color == Color.WHITE ? "R" : "r";
    }

    @Override
    public List<Position> getPossibleMoves() {
        List<Position> moves = new ArrayList<>();
        int column = getColumn();
        int row = getRow();

        //Torres movem na horizontal e na vertical
        //Movimentos em 4 direções
        int[][] directions = {
                {-1, 0},    //left
                {1, 0},     //right
                {0, -1},    //up
                {0, 1}      //down
        };

        for (int[] direction : directions) {
            int dx = direction[0];
            int dy = direction[1];

            //Continuar a mover nesta direção até encontrar outra peça ou o final do tabuleiro
            for (int i = 1; i < 8; i++) {
                int newCol = column + dx * i;
                int newRow = row + dy * i;

                //Vê se a posição é válida
                if (!board.isValidPosition(newCol, newRow)) {
                    break;
                }

                //Vê se a posição está ocupada
                Piece pieceAtPosition = board.getPieceAt(newCol, newRow);
                if (pieceAtPosition == null) {
                    moves.add(new Position(newCol, newRow));
                } else if (pieceAtPosition.getColor() != this.color) {
                    moves.add(new Position(newCol, newRow));
                } else {
                    break;
                }
            }
        }

        return moves;
    }

    @Override
    public PieceType getType() {
        return PieceType.ROOK; // substitui pelo tipo correto
    }

}
