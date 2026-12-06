package domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BombSquadChargeTest {

    private static BombSquadCharge armedCharge() {
        BombSquadCharge charge = new BombSquadCharge();
        charge.arm();
        return charge;
    }

    private static BombSquadCharge pendingCharge() {
        BombSquadCharge charge = armedCharge();
        charge.absorbKitten();
        return charge;
    }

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

    @Test
    void requireNotArmed_armed_throwsAlreadyArmed() {
        BombSquadCharge charge = armedCharge();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class, charge::requireNotArmed);
        assertEquals("gameManager.bombSquad.alreadyArmed", ex.getMessage());
    }

    @Test
    void expire_armed_isNotArmed() {
        BombSquadCharge charge = armedCharge();

        charge.expire();

        assertFalse(charge.isArmed());
    }

    @Test
    void isDefusePending_newCharge_returnsFalse() {
        assertFalse(new BombSquadCharge().isDefusePending());
    }

    @Test
    void absorbKitten_armed_defuseIsPending() {
        BombSquadCharge charge = armedCharge();

        charge.absorbKitten();

        assertTrue(charge.isDefusePending());
    }

    @Test
    void absorbKitten_armed_isNoLongerArmed() {
        BombSquadCharge charge = armedCharge();

        charge.absorbKitten();

        assertFalse(charge.isArmed());
    }

    @Test
    void absorbKitten_notArmed_noDefusePending() {
        BombSquadCharge charge = new BombSquadCharge();

        charge.absorbKitten();

        assertFalse(charge.isDefusePending());
    }

    @Test
    void usePendingDefuse_pending_noDefusePending() {
        BombSquadCharge charge = pendingCharge();

        charge.usePendingDefuse();

        assertFalse(charge.isDefusePending());
    }

    @Test
    void expire_defusePending_keepsDefusePending() {
        BombSquadCharge charge = pendingCharge();

        charge.expire();

        assertTrue(charge.isDefusePending());
    }
}