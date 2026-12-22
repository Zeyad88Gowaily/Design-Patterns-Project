package nonprofit.command;

import java.util.Stack;

public class CommandHistory {
    private final Stack<Command> history = new Stack<>();

    public boolean run(Command cmd) {
        if (cmd != null && cmd.execute()) {
            history.push(cmd);
            return true;
        }
        return false;
    }

    public boolean undoLast() {
        if (history.isEmpty()) {
            return false;
        }
        return history.pop().undo();
    }

    public String getLastDescription() {
        if (history.isEmpty())
        {
            return "";
        }
        return history.peek().getDescription();
    }

    public boolean isEmpty() {
        return history.isEmpty();
    }
}
