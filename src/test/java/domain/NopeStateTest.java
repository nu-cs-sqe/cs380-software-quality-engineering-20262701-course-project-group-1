package domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NopeStateTest {

    @Test
    void isActive_newState_returnsFalse() {
        assertFalse(new NopeState().isActive());
    }
}