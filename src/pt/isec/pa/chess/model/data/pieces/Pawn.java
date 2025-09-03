package pt.isec.pa.chess.model.data.pieces;

import pt.isec.pa.chess.model.data.Board;
import pt.isec.pa.chess.model.data.Color;
import pt.isec.pa.chess.model.data.Position;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa uma peça Pawn (Peão)
 */
public class Pawn extends Piece
{

    /**
     * Construtor
     *
     * @param board O Tabuleiro de xadrez
     * @param color A cor da peça Color.WHITE ou Color.BLACK
     * @param column A coluna (de 0 a 7, correspondente a A a H)
     * @param row A linha (de 0 a 7, correspondente a 1-8)
     */
    public Pawn(Board board, Color color, int column, int row)
    {
        super(board, color, column, row);
    }

    @Override
    protected String getPieceLetter()
    {
        return color == Color.WHITE ? "P" : "p";
    }

    @Override
    public List<Position> getPossibleMoves()
    {
        List<Position> moves = new ArrayList<>();
        int column = getColumn();
        int row = getRow();

        //Peões movem-se em direções diferentes dependendo da sua cor
        int direction = color == Color.WHITE ? 1 : -1; //Branco move para cima, preto move para baixo

        int newRow = row + direction;
        if(board.isValidPosition(column, newRow))
        {
            if(board.getPieceAt(column, newRow) == null)
            {
                moves.add(new Position(column, newRow));
            }

            //Movimento inicial de 2 casas (só pode acontecer se ainda não se moveu)
            if(!hasMoved)
            {
                int doubleRow = row + 2 * direction;
                if(board.isValidPosition(column, doubleRow))
                {
                    if(board.getPieceAt(column, doubleRow) == null)
                    {
                        moves.add(new Position(column, doubleRow));
                    }
                }
            }
        }

        //Captura de outra peça na diagonal
        int[] captureColumns = {column - 1, column + 1};
        for(int captureCol : captureColumns)
        {
            if(board.isValidPosition(captureCol, newRow))
            {
                Piece pieceAtPosition = board.getPieceAt(captureCol, newRow);
                if(pieceAtPosition != null && pieceAtPosition.getColor() != this.color)
                {
                    moves.add(new Position(captureCol, newRow));
                }
            }
        }

        //Captura en passant
        int enPassantRow = color == Color.WHITE ? 4 : 3;
        if(row == enPassantRow)
        {
            int[] enPassantColumns = {column - 1, column + 1};
            for(int enPassantCol : enPassantColumns)
            {
                if(board.isValidPosition(enPassantCol, row))
                {
                    Piece adjacentPiece = board.getPieceAt(enPassantCol, row);

                    if(adjacentPiece instanceof Pawn && adjacentPiece.getColor() != this.color && wasJustMovedTwoSquares(adjacentPiece))
                    {
                        moves.add(new Position(enPassantCol, newRow));
                    }
                }
            }
        }
        return moves;
    }

    /**
     * Determina se o peão pode ser promovido com base na sua posição atual
     *
     * @return true se o peão estiver na última fila do lado oposto do tabuleiro, false se não
     */
    public boolean canBePromoted()
    {
        return (color ==Color.WHITE && getRow() == 7) || (color ==Color.BLACK && getRow() ==0);
    }

    /**
     * Promove o peão para outro tipo de peça
     *
     * @param promotionPiece O tipo de peça para o qual se quer promover (Queen, Rook, Bishop, Knight)
     * @return Uma nova peça do tipo pedido
     * @throws IllegalStateException se a promoção não for possível ou se tiver seleccionado um tipo de peça inválido
     * @throws IllegalArgumentException se a peça não pode ser criada
     */
    public Piece promote(Class<? extends Piece> promotionPiece)
    {
        if(!canBePromoted())
        {
            throw new IllegalStateException("Pawn can't be promoted");
        }

        //Restringir promoção para peças válidas (Rainha, Torre, Bispo, Cavalo)
        if(!isValidPromotionPiece(promotionPiece))
        {
            throw new IllegalStateException("Invalid promotion piece type");
        }

        try
        {
            Constructor<? extends Piece> constructor = promotionPiece.getConstructor(Board.class, boolean.class, int.class, int.class);
            return constructor.newInstance(board,color,getColumn(),getRow());
        }
        catch(Exception e)
        {
            throw new IllegalArgumentException("Cannot create a promotion piece", e);
        }
    }

    /**
     * Valida se a peça selecionada é uma peça válida para promoção
     * @param pieceClass A class da peça que é para validar
     * @return true se a peça é de um tipo válido para promoção, falso se não
     */
    private boolean isValidPromotionPiece(Class<? extends Piece> pieceClass)
    {
        return pieceClass == Queen.class ||
                pieceClass == Rook.class ||
                pieceClass == Bishop.class ||
                pieceClass == Knight.class;
    }

    /**
     * Determina se um peão acabou de se mover dois quadrados
     *
     * @param piece O peão que é para verificar
     * @return  true se o peão acabou de se mover dois quadrados
     * @implNote Este é um placeholder para ser desenvolvido noutros stages
     */
    private boolean wasJustMovedTwoSquares(Piece piece) {
        Position lastDoubleStep = board.getLastDoubleStepPawnPosition();
        return lastDoubleStep != null &&
                lastDoubleStep.getColumn() == piece.getColumn() &&
                lastDoubleStep.getRow() == piece.getRow();
    }

    @Override
    public PieceType getType() {
        return PieceType.PAWN; // substitui pelo tipo correto
    }

}
