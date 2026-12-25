package nonprofit.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CommandHistoryTest {
    private static class Action implements Command {
        final String name;
        boolean succeeds = true;

        Action(String name) { this.name = name; }
        public boolean execute() { return succeeds; }
        public boolean undo() {
            if (!succeeds) throw new IllegalStateException("Blocked");
            return true;
        }
        public String getDescription() { return name; }
    }

    @Test
    void redoFollowsOriginalOrderUntilANewActionSucceeds() {
        CommandHistory history = new CommandHistory();
        history.run(new Action("First"));
        history.run(new Action("Second"));
        assertTrue(history.undoLast());
        assertTrue(history.undoLast());
        assertEquals("First", history.getRedoDescription());
        assertTrue(history.redoLast());
        assertEquals("First", history.getLastDescription());
        Action next = new Action("New");
        next.succeeds = false;
        assertFalse(history.run(next));
        assertEquals("Second", history.getRedoDescription());
        next.succeeds = true;
        assertTrue(history.run(next));
        assertFalse(history.redoLast());
        assertEquals("New", history.getLastDescription());
    }

    @Test
    void failedUndoAndRedoStayAvailableForRetry() {
        CommandHistory history = new CommandHistory();
        Action action = new Action("Register");
        history.run(action);
        action.succeeds = false;
        assertThrows(IllegalStateException.class, history::undoLast);
        assertEquals("Register", history.getLastDescription());
        assertFalse(history.redoLast());
        action.succeeds = true;
        assertTrue(history.undoLast());
        action.succeeds = false;
        assertFalse(history.redoLast());
        assertTrue(history.isEmpty());
        assertEquals("Register", history.getRedoDescription());
        action.succeeds = true;
        assertTrue(history.redoLast());
        assertTrue(history.undoLast());
    }

    @Test
    void runsTracksAndUndoesLastCommand() {
        boolean[] active = {false};
        Command toggle = new Command() {
            @Override
            public boolean execute() {
                active[0] = true;
                return true;
            }

            @Override
            public boolean undo() {
                active[0] = false;
                return true;
            }

            @Override
            public String getDescription() {
                return "Toggle flag";
            }
        };

        CommandHistory history = new CommandHistory();
        assertTrue(history.isEmpty());
        assertFalse(history.undoLast());

        assertTrue(history.run(toggle));
        assertTrue(active[0]);
        assertEquals("Toggle flag", history.getLastDescription());

        assertTrue(history.undoLast());
        assertFalse(active[0]);
        assertTrue(history.isEmpty());
        assertFalse(history.undoLast());
    }

    @Test
    void doesNotPushFailedCommand() {
        Command failing = new Command() {
            @Override public boolean execute() { return false; }
            @Override public boolean undo() { return true; }
            @Override public String getDescription() { return "Fail"; }
        };

        CommandHistory history = new CommandHistory();
        assertFalse(history.run(failing));
        assertTrue(history.isEmpty());
    }
}
