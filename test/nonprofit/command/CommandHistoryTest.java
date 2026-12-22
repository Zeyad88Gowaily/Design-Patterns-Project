package nonprofit.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CommandHistoryTest {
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
