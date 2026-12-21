package nonprofit.model;

import java.util.List;

/** Each state decides which transitions and activities are allowed. */
public enum EventState {
    PLANNED {
        @Override public List<EventState> nextStates() { return List.of(OPEN, CANCELLED); }
    },
    OPEN {
        @Override public List<EventState> nextStates() { return List.of(ONGOING, CANCELLED); }
        @Override public boolean allowsRegistration() { return true; }
    },
    ONGOING {
        @Override public List<EventState> nextStates() { return List.of(COMPLETED, CANCELLED); }
        @Override public boolean allowsCheckIn() { return true; }
    },
    COMPLETED, CANCELLED;

    public List<EventState> nextStates() { return List.of(); }
    public boolean allowsRegistration() { return false; }
    public boolean allowsCheckIn() { return false; }
}
