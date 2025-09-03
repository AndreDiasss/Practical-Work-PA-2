package pt.isec.pa.chess.model.data.pieces;

import pt.isec.pa.chess.model.data.Board;
import pt.isec.pa.chess.model.data.Color;
import pt.isec.pa.chess.model.data.Position;

import java.util.ArrayList;
import java.util.List;

public class King extends Piece {
    private boolean hasMoved = false;
    public King(Board board, Color color, int column, int row) {
        super(board, color, column, row);
    }

    @Override
    protected String getPieceLetter() {
        return color == Color.WHITE ? "K" : "k";
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    @Override
    public List<Position> getPossibleMoves() {
        List<Position> moves = new ArrayList<>();
        int column = getColumn();
        int row = getRow();

        int[][] directions = {
                {-1, -1}, {-1, 0}, {-1, 1},
                {0, -1}, {0, 1},
                {1, -1}, {1, 0}, {1, 1}
        };

        for (int[] direction : directions) {
            int newCol = column + direction[0];
            int newRow = row + direction[1];

            if (board.isValidPosition(newCol, newRow)) {
                Piece pieceAtPosition = board.getPieceAt(newCol, newRow);
                if (pieceAtPosition == null || pieceAtPosition.getColor() != this.color) {
                    moves.add(new Position(newCol, newRow));
                }
            }
        }

        //lógica de ROQUE: só se o Rei ainda NÃO se moveu
        if (!this.hasMoved) {
            Color opponentColor = (color == Color.WHITE) ? Color.BLACK : Color.WHITE;

            // 2.1) Roque pequeno (lado do Rei → a Torre está na coluna 7)
            //      - torre na mesma linha, coluna 7, sem ter se movido
            Piece rookKingSide = board.getPieceAt(board.SIZE - 1, row);
            if (rookKingSide instanceof Rook && rookKingSide.getColor() == color && !rookKingSide.hasMoved()) {
                // Verificar se colunas entre (column+1) e (6) estão vazias
                boolean caminhoLivre = true;
                for (int c = column + 1; c < board.SIZE - 1; c++) {
                    if (board.getPieceAt(c, row) != null) {
                        caminhoLivre = false;
                        break;
                    }
                }
                // Verificar que o Rei não está em cheque e que as casas que passará (column+1, column+2) não estão atacadas
                if (caminhoLivre
                        && !isSquareAttacked(column, row, opponentColor)       // não está em cheque agora
                        && !isSquareAttacked(column + 1, row, opponentColor)   // casa intermediária livre de ataque
                        && !isSquareAttacked(column + 2, row, opponentColor))  // casa destino livre de ataque
                {
                    // Adiciona a posição final do Rei (duas colunas à direita)
                    moves.add(new Position(column + 2, row));
                }
            }

            // 2.2) Roque grande (lado da Torre da 'a', coluna 0)
            Piece rookQueenSide = board.getPieceAt(0, row);
            if (rookQueenSide instanceof Rook && rookQueenSide.getColor() == color && !rookQueenSide.hasMoved()) {
                // Verificar se colunas entre 1 e (column-1) estão vazias
                boolean caminhoLivre = true;
                for (int c = 1; c < column; c++) {
                    if (board.getPieceAt(c, row) != null) {
                        caminhoLivre = false;
                        break;
                    }
                }
                // Verificar que o Rei não está em cheque e que as casas que passará (column-1, column-2) não estão atacadas
                if (caminhoLivre
                        && !isSquareAttacked(column, row, opponentColor)
                        && !isSquareAttacked(column - 1, row, opponentColor)
                        && !isSquareAttacked(column - 2, row, opponentColor)) {
                    // Adiciona a posição final do Rei (duas colunas à esquerda)
                    moves.add(new Position(column - 2, row));
                }
            }
        }

        return moves;
    }

    @Override
    public PieceType getType() {
        return PieceType.KING; // substitui pelo tipo correto
    }

    private boolean isSquareAttacked(int c, int r, Color opponentColor) {
        // Percorre todo o tabuleiro, procura peças do opponentColor e vê se elas podem se mover para (c,r)
        for (int rowIt = 0; rowIt < Board.SIZE; rowIt++) {
            for (int colIt = 0; colIt < Board.SIZE; colIt++) {
                Piece p = board.getPieceAt(colIt, rowIt);
                if (p != null && p.getColor() == opponentColor) {
                    // usa getPossibleMoves “puro” (sem filtro de deixar o Rei em cheque)
                    // — se alguma delas tiver (c,r) como destino possível, então (c,r) está atacada.
                    for (Position pos : p.getPossibleMoves()) {
                        if (pos.getColumn() == c && pos.getRow() == r)
                            return true;
                    }
                }
            }
        }
        return false;
    }
}