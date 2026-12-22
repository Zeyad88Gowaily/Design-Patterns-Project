package nonprofit.command;

public interface Command {
    boolean execute();
    boolean undo();
    String getDescription();
}
