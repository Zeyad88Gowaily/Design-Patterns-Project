package nonprofit.model;

import static nonprofit.model.EventState.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class EventStateTest {
    private final Event event = new Event("Workshop", "2026-11-02", "Town hall");

    @ParameterizedTest
    @EnumSource
    void registrationRequiresOpenAndCheckInRequiresOngoing(EventState stage) {
        assertEquals(stage == OPEN, stage.allowsRegistration());
        assertEquals(stage == ONGOING, stage.allowsCheckIn());
    }

    @Test
    void followsTheLifecycleWithoutSkippingOrReopening() {
        assertEquals("PLANNED", event.getStatus());
        assertThrows(IllegalStateException.class, () -> event.transitionTo(ONGOING));
        event.transitionTo(OPEN);
        event.transitionTo(ONGOING);
        assertThrows(IllegalStateException.class, () -> event.transitionTo(OPEN));
        event.transitionTo(COMPLETED);
        assertThrows(IllegalStateException.class, () -> event.transitionTo(CANCELLED));
        assertEquals("COMPLETED", event.getStatus());
    }

    @ParameterizedTest
    @EnumSource(names = {"PLANNED", "OPEN", "ONGOING"})
    void cancellationIsFinalAtEveryActiveStage(EventState stage) {
        if (stage != PLANNED) event.transitionTo(OPEN);
        if (stage == ONGOING) event.transitionTo(ONGOING);
        event.transitionTo(CANCELLED);
        assertThrows(IllegalStateException.class, () -> event.transitionTo(OPEN));
        assertEquals("CANCELLED", event.getStatus());
    }
}
