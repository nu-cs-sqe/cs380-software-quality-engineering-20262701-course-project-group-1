package domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NopeStateTest {

    @Test
    void isActive_newState_returnsFalse() {
        assertFalse(new NopeState().isActive());
    }

    @Test
    void toggle_once_isActive() {
        NopeState nope = new NopeState();

        nope.toggle();

        assertTrue(nope.isActive());
    }

    @Test
    void toggle_twice_isNotActive() {
        NopeState nope = new NopeState();

        nope.toggle();
        nope.toggle();

        assertFalse(nope.isActive());
    }

    @Test
    void wasLastPlayNoped_newState_returnsFalse() {
        assertFalse(new NopeState().wasLastPlayNoped());
    }

    @Test
    void resolvePlay_afterOneNope_lastPlayWasNoped() {
        NopeState nope = new NopeState();
        nope.toggle();

        nope.resolvePlay();

        assertTrue(nope.wasLastPlayNoped());
    }

    @Test
    void resolvePlay_noNope_lastPlayWasNotNoped() {
        NopeState nope = new NopeState();

        nope.resolvePlay();

        assertFalse(nope.wasLastPlayNoped());
    }

    @Test
    void resolvePlay_afterOneNope_clearsPendingNope() {
        NopeState nope = new NopeState();
        nope.toggle();

        nope.resolvePlay();

        assertFalse(nope.isActive());
    }

    @Test
    void resolvePlay_nopedPlayThenCleanPlay_lastPlayWasNotNoped() {
        NopeState nope = new NopeState();
        nope.toggle();
        nope.resolvePlay();

        nope.resolvePlay();

        assertFalse(nope.wasLastPlayNoped());
    }
}