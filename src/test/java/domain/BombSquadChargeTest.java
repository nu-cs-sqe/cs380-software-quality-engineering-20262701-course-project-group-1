package domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BombSquadChargeTest {

    @Test
    void isArmed_newCharge_returnsFalse() {
        assertFalse(new BombSquadCharge().isArmed());
    }

    @Test
    void arm_newCharge_isArmed() {
        BombSquadCharge charge = new BombSquadCharge();

        charge.arm();

        assertTrue(charge.isArmed());
    }

    @Test
    void requireNotArmed_newCharge_doesNotThrow() {
        BombSquadCharge charge = new BombSquadCharge();

        assertDoesNotThrow(charge::requireNotArmed);
    }
}