import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.isec.pa.chess.model.data.Board;
import pt.isec.pa.chess.model.data.Color;
import pt.isec.pa.chess.model.data.pieces.Pawn;
import pt.isec.pa.chess.model.data.pieces.Piece;

import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {
    private Board board;

    @BeforeEach
    public void setUp() {
        board = new Board();
    }

    @Test
    public void testPosicaoValida() {
        assertTrue(board.isValidPosition(0, 0), "A1 deve ser válido");
        assertTrue(board.isValidPosition(7, 7), "H8 deve ser válido");
        assertFalse(board.isValidPosition(-1, 0), "Coluna -1 não é válida");
        assertFalse(board.isValidPosition(0, 8), "Linha 8 não é válida");
    }

    @Test
    public void testSetGetRemovePiece() {
        Pawn pawn = new Pawn(board, Color.WHITE, 3, 3);
        board.setPiece(3, 3, pawn);
        assertEquals(pawn, board.getPieceAt(3, 3), "Deve retornar a peça inserida em d4");

        Piece removed = board.removePiece(3, 3);
        assertEquals(pawn, removed, "removePiece deve retornar a peça que estava em d4");
        assertNull(board.getPieceAt(3, 3), "Após remover, d4 deve estar vazia");
    }
}
