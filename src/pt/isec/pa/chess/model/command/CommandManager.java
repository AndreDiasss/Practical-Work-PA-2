package pt.isec.pa.chess.model.command;

import java.util.Stack;

public class CommandManager {
    private final Stack<Command> undoStack = new Stack<>();
    private final Stack<Command> redoStack = new Stack<>();

    public void executeCommand(Command command) {
        if (command.execute()) {
            undoStack.push(command);
            redoStack.clear();
        }
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            System.out.println("Entrou no undo");
            Command command = undoStack.pop();
            command.undo();
            redoStack.push(command);
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            System.out.println("Entrou no redo");
            Command command = redoStack.pop();
            command.execute();
            undoStack.push(command);
        }
    }
}