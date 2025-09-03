package pt.isec.pa.chess.model.command;

import pt.isec.pa.chess.model.data.ChessGame;
import pt.isec.pa.chess.model.data.Position;
import pt.isec.pa.chess.model.data.pieces.Piece;
import pt.isec.pa.chess.model.data.Color;

public class MoveCommand implements Command {
    private final ChessGame game;
    private final Position from;
    private final Position to;
    private Piece movedPiece;
    private Piece capturedPiece;
    private boolean movedPieceHadMoved;
    private Color turnBeforeMove;

    public MoveCommand(ChessGame game, Position from, Position to) {
        this.game = game;
        this.from = from;
        this.to = to;
    }

    @Override
    public boolean execute()
    {
        movedPiece = game.getBoard().getPieceAt(from.getColumn(), from.getRow());
        capturedPiece = game.getBoard().getPieceAt(to.getColumn(), to.getRow());
        turnBeforeMove = game.getCurrentTurn();

        if (movedPiece != null)
        {
            movedPieceHadMoved = movedPiece.hasMoved();
        }

        boolean success = game.movePiece(from, to);

        if (!success)
        {
            movedPiece = null;
            capturedPiece = null;
        }

        return success;
    }

    @Override
    public void undo()
    {
        if (movedPiece == null)
        {
            return;
        }

        game.getBoard().removePiece(to.getColumn(), to.getRow());
        movedPiece.moveTo(from);

        movedPiece.setMoved(movedPieceHadMoved);

        game.getBoard().setPiece(from.getColumn(), from.getRow(), movedPiece);

        if (capturedPiece != null) {
            game.getBoard().setPiece(to.getColumn(), to.getRow(), capturedPiece);
        }

        game.setCurrentTurn(turnBeforeMove);
    }
}