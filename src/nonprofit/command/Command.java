package nonprofit.command;

// Command interface for undoable event actions.
public interface Command {
    boolean execute();
    boolean undo();
    String getDescription();
}
