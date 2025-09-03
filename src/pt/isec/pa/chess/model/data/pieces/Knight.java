package pt.isec.pa.chess.model.data.pieces;

import pt.isec.pa.chess.model.data.Board;
import pt.isec.pa.chess.model.data.Color;
import pt.isec.pa.chess.model.data.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa uma peça Knight (Cavalo)
 */
public class Knight extends Piece
{

    /**
     * Construtor
     *
     * @param board O tabuleiro de xadrez
     * @param color A cor da peça Color.WHITE ou Color.BLACK
     * @param column A coluna (de 0 a 7, correspondente a A a H)
     * @param row A linha (de 0 a 7, correspondente a 1 a 8)
     */
    public Knight(Board board, Color color, int column, int row)
    {
        super(board, color, column, row);
    }

    @Override
    protected String getPieceLetter()
    {
        return color == Color.WHITE ? "N" : "n";
    }

    @Override
    public List<Position> getPossibleMoves()
    {
        List<Position> moves = new ArrayList<>();
        int column = getColumn();
        int row = getRow();

        //Cavalo move em L - 2 casas numa direção, depois uma casa perpendicular
        int[][] offsets = {
                {-2, -1}, {-2, 1},      //dois para a esquerda, um para cima/baixo
                {2, -1}, {2, 1},        //dois para a direita, um para cima/baixo
                {-1, -2}, {1, -2},       //um para a esquerda/direita, dois para cima
                {-1, 2}, {1, 2},        //um para a esquerda/direita, dois para baixo
        };

        for(int[] offset : offsets)
        {
            int newCol = column + offset[0];
            int newRow = row + offset[1];

            if(board.isValidPosition(newCol, newRow))
            {
                Piece pieceAtPosition = board.getPieceAt(newCol, newRow);
                if(pieceAtPosition == null || pieceAtPosition.getColor() != color)
                {
                    moves.add(new Position(newCol, newRow));
                }
            }
        }
        return moves;
    }

    @Override
    public PieceType getType() {
        return PieceType.KNIGHT; // substitui pelo tipo correto
    }

}
