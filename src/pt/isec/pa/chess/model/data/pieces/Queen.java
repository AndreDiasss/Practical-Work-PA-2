package pt.isec.pa.chess.model.data.pieces;

import pt.isec.pa.chess.model.data.Board;
import pt.isec.pa.chess.model.data.Color;
import pt.isec.pa.chess.model.data.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa uma peça Queen (Rainha)
 */
public class Queen extends Piece {

    /**
     * Construtor
     *
     * @param board O tabuleiro de xadrez
     * @param color A cor da peça Color.WHITE ou Color.BLACK
     * @param column A coluna (de 0 a 7, correspondente a A a H)
     * @param row A linha (de 0 a 7, correspondente a 1 a 8)
     */
    public Queen(Board board, Color color, int column, int row) {
        super(board, color, column, row);
    }

    @Override
    protected String getPieceLetter()
    {
        return color == Color.WHITE ? "Q" : "q";
    }

    @Override
    public List<Position> getPossibleMoves()
    {
        List<Position> moves = new ArrayList<>();
        int column = getColumn();
        int row = getRow();

        // A rainha move como a torre e o bispo juntos - horizontal, vertical e diagonal
        int[][] directions = {
                {-1, 0},    //esquerda
                {1, 0},     //direita
                {0, -1},    //cima
                {0, 1},     //baixo
                {-1, -1},   //cima-esquerda
                {-1, 1},    //baixo-esquerda
                {1, -1},   //cima-direta
                {1, 1}      //baixo-direita
        };

        for (int[] direction : directions)
        {
            int dx = direction[0];
            int dy = direction[1];

            for(int i=1; i<8;i++)
            {
                int newCol = column + dx * i;
                int newRow = row + dy * i;

                if(!board.isValidPosition(newCol, newRow))
                {
                    break;
                }

                Piece pieceAtPosition = board.getPieceAt(newCol, newRow);
                if(pieceAtPosition == null || pieceAtPosition.getColor() != this.color)
                {
                    moves.add(new Position(newCol, newRow));
                }
                else
                {
                    break;
                }
            }
        }
        return moves;
    }

    @Override
    public PieceType getType() {
        return PieceType.QUEEN; // substitui pelo tipo correto
    }

}
