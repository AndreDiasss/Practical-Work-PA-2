package pt.isec.pa.chess.model.command;

public interface Command {
    boolean execute();
    void undo();
}