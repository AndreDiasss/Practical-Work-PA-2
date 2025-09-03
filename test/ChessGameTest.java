import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.isec.pa.chess.model.ChessGameManager;
import pt.isec.pa.chess.model.data.*;
import pt.isec.pa.chess.model.data.pieces.PieceType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ChessGameTest {
    private ChessGame game;

    @BeforeEach
    public void setUp() {
        Player white = new Player(Color.WHITE, "Alice");
        Player black = new Player(Color.BLACK, "Bob");
        game = new ChessGame(white, black);
        game.startNewGame();
    }

    @Test
    public void testPosicoesIniciais() {
        // Verifica se a torre branca está em a1
        String pieceA1 = game.getPieceTextAt(new Position(0, 0));
        assertTrue(pieceA1.startsWith("R"), "Espera-se um Rook em a1");

        // Verifica se o cavalo branco está em b1
        String pieceB1 = game.getPieceTextAt(new Position(1, 0));
        assertTrue(pieceB1.startsWith("N"), "Espera-se um Knight em b1");

        // Verifica se o rei preto está em e8
        String pieceE8 = game.getPieceTextAt(new Position(4, 7));
        assertTrue(pieceE8.startsWith("k"), "Espera-se um King preto em e8");

        // Verifica se os peões estão nas posições corretas
        for (int col = 0; col < Board.SIZE; col++) {
            String pawnWhite = game.getPieceTextAt(new Position(col, 1));
            assertTrue(pawnWhite.startsWith("P"), "Espera-se um Pawn branco em " + (char)('a' + col) + "2");

            String pawnBlack = game.getPieceTextAt(new Position(col, 6));
            assertTrue(pawnBlack.startsWith("p"), "Espera-se um Pawn preto em " + (char)('a' + col) + "7");
        }
    }

    @Test
    public void testMovimentoPeaoValido() {
        // Primeiro movimento: peão de e2 para e4
        Position from = new Position(4, 1); // e2
        Position to = new Position(4, 3);   // e4

        boolean moved = game.movePiece(from, to);
        assertTrue(moved, "Movimento inicial de peão branco de e2 para e4 deve ser válido");

        // Agora deve haver um peão em e4 e e2 deve estar vazio
        String pieceE4 = game.getPieceTextAt(to);
        assertTrue(pieceE4.startsWith("P"), "Após mover, espera-se Pawn em e4");
        String pieceE2 = game.getPieceTextAt(from);
        assertEquals("-", pieceE2, "Após mover, e2 deve estar vazio");

        // O turno deve passar para o jogador preto
        assertEquals(Color.BLACK, game.getCurrentTurn(), "Após mover, deve ser vez do jogador preto");
    }

    @Test
    public void testMovimentoCavaloValido() {
        // Cavalo branco de g1 (6,0) → f3 (5,2)
        Position from = new Position(6, 0);
        Position to   = new Position(5, 2);
        List<Position> movesKnight = game.getPossibleMoves(from);
        assertTrue(movesKnight.contains(to), "f3 deve estar nos movimentos possíveis de g1");

        boolean moved = game.movePiece(from, to);
        assertTrue(moved, "Movimento de cavalo de g1 para f3 deve ser válido");

        String pieceF3 = game.getPieceTextAt(to);
        assertTrue(pieceF3.startsWith("N"), "Após mover, espera-se Knight em f3");
    }

    @Test
    void testSmallCastleWhite() {
        ChessGameManager gameManager = new ChessGameManager();

        //Branco: peão de e2 → e4 (libera e2 para permitir ao bispo sair)
        assertTrue(gameManager.movePiece(new Position(4, 1), new Position(4, 3)),
                "Peão de e2→e4 deveria ser legal");
        //Preto: peão de a7 → a6 (jogada qualquer, só para alternar turno)
        assertTrue(gameManager.movePiece(new Position(0, 6), new Position(0, 5)),
                "Peão de a7→a6 deveria ser legal");

        //Branco: bispo de f1 → c4
        assertTrue(gameManager.movePiece(new Position(5, 0), new Position(2, 3)),
                "Bispo de f1→c4 deveria ser legal");
        //Preto: peão de a6 → a5 (jogada qualquer)
        assertTrue(gameManager.movePiece(new Position(0, 5), new Position(0, 4)),
                "Peão de a6→a5 deveria ser legal");

        //Branco: cavalo de g1 → h3
        assertTrue(gameManager.movePiece(new Position(6, 0), new Position(7, 2)),
                "Cavalo de g1 → h3 deveria ser legal");
        //Preto: peão de b7 → b6 (jogada qualquer)
        assertTrue(gameManager.movePiece(new Position(1, 6), new Position(1, 5)),
                "Peão de b7 → b6 deveria ser legal");

        //Agora f1 e g1 (colunas 5 e 6 na linha 0) estão livres → roque pequeno é possível.
        //Branco tenta rocar: rei em e1 (4,0) e torre em h1 (7,0)
        boolean castled = gameManager.castle(
                new Position(4, 0),   // posição atual do Rei branco
                new Position(7, 0)    // posição atual da Torre branca em h1
        );
        assertTrue(castled, "O roque pequeno deveria ter sido executado com sucesso.");

        // Agora, verificar posições:
        //- Rei deve ter ido para g1 -> Position(col=6, row=0)
        //- Torre deve ter ido para f1 -> Position(col=5, row=0)
        String reiEmG1 = gameManager.getPieceAt(new Position(6, 0));
        String torreEmF1 = gameManager.getPieceAt(new Position(5, 0));

        //'K' representa Rei branco, 'R' representa Torre branca.
        assertEquals("Kg1", reiEmG1, "Rei branco deveria estar em g1 (col=6, row=0)");
        assertEquals("Rf1", torreEmF1, "Torre branca deveria estar em f1 (col=5, row=0)");

        //verificar que o turno mudou para o preto após o roque:
        assertEquals(pt.isec.pa.chess.model.data.Color.BLACK,
                gameManager.getCurrentTurn(),
                "Depois do roque, o turno deve ser do preto.");
    }
}
