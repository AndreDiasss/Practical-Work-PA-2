package pt.isec.pa.chess.model.data.pieces;

import pt.isec.pa.chess.model.data.Board;
import pt.isec.pa.chess.model.data.Color;

/**
 * Fábrica para criação de peças de xadrez
 * Implementa o padrão factory
 * */
public class PieceFactory {

    /**
     * Construtor privado para prevenir instanciação
     */
    private PieceFactory() {}

    /**
     * Cria uma peça com base no tipo da peça.
     *
     * @param type Tipo da peça (enum)
     * @param board O tabuleiro
     * @param color A cor da peça
     * @param column Coluna da peça (0-7)
     * @param row Linha da peça (0-7)
     * @return Instância da peça apropriada
     */
    public static Piece createPiece(PieceType type, Board board, Color color, int column, int row) {
        return switch (type) {
            case KING -> new King(board, color, column, row);
            case QUEEN -> new Queen(board, color, column, row);
            case ROOK -> new Rook(board, color, column, row);
            case BISHOP -> new Bishop(board, color, column, row);
            case KNIGHT -> new Knight(board, color, column, row);
            case PAWN -> new Pawn(board, color, column, row);
        };
    }

    /**
     * Cria uma peça a partir da sua representação textual.
     *
     * @param board O tabuleiro onde a peça será colocada
     * @param text Representação textual da peça (ex: "Kf1", "Qh8", "Bb7*")
     * @return Instância da peça apropriada
     */
    public static Piece createPieceFromText(Board board, String text) {
        if (text == null || text.length() < 3){
            throw new IllegalArgumentException("Representação inválida da peça: " + text);
        }

        //Verifica se a peça já se moveu (termina com *)
        boolean hasMoved = !text.endsWith("*");
        if(!hasMoved) {
            text = text.substring(0, text.length() - 1);
        }

        char letter = text.charAt(0);
        char columnChar = text.charAt(1);
        int rowNumber = Character.getNumericValue(text.charAt(2));


        int column = columnChar - 'a';
        int row = rowNumber - 1;

        Color color = Character.isUpperCase(letter) ? Color.WHITE : Color.BLACK;

        Piece piece = switch (Character.toLowerCase(letter)) {
            case 'k' -> new King(board, color, column, row);
            case 'q' -> new Queen(board, color, column, row);
            case 'r' -> new Rook(board, color, column, row);
            case 'b' -> new Bishop(board, color, column, row);
            case 'n' -> new Knight(board, color, column, row);
            case 'p' -> new Pawn(board, color, column, row);
            default -> throw new IllegalArgumentException("Tipo de peça desconhecido: " + letter);
        };

        // Setar manualmente hasMoved
        if (!hasMoved) {
            piece.setMoved(false);
        }

        return piece;
    }
}
