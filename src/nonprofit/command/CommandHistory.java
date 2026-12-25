package nonprofit.command;

import java.util.ArrayDeque;
import java.util.Deque;

// Move commands only after their database operation succeeds.
public class CommandHistory {
    private final Deque<Command> history = new ArrayDeque<>();
    private final Deque<Command> redo = new ArrayDeque<>();

    public boolean run(Command command) {
        if (command == null || !command.execute()) return false;
        history.push(command);
        redo.clear();
        return true;
    }

    public boolean undoLast() {
        if (history.isEmpty() || !history.peek().undo()) return false;
        redo.push(history.pop());
        return true;
    }

    public boolean redoLast() {
        if (redo.isEmpty() || !redo.peek().execute()) return false;
        history.push(redo.pop());
        return true;
    }

    public String getLastDescription() {
        return history.isEmpty() ? "" : history.peek().getDescription();
    }

    public String getRedoDescription() {
        return redo.isEmpty() ? "" : redo.peek().getDescription();
    }

    public boolean isEmpty() {
        return history.isEmpty();
    }
}
