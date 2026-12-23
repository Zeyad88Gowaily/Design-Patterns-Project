package nonprofit.command;

import java.util.Stack;

// Stores executed commands in a stack so the last one can be undone.
public class CommandHistory {
    private final Stack<Command> history = new Stack<>();

    public boolean run(Command command) {
        if (command != null && command.execute()) {
            history.push(command);
            return true;
        }
        return false;
    }

    // Pop and undo the most recently executed command.
    public boolean undoLast() {
        if (history.isEmpty()) {
            return false;
        }
        Command last = history.pop();
        return last.undo();
    }

    public String getLastDescription() {
        if (history.isEmpty()) {
            return "";
        }
        return history.peek().getDescription();
    }

    public boolean isEmpty() {
        return history.isEmpty();
    }
}
