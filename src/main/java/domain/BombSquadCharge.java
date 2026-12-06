package domain;

/**
 * The charge a Bomb Squad Cat arms. It protects the current player's next draw only.
 *
 * <p>An armed charge expires if the turn ends without that draw, or if the draw is not an
 * Exploding Kitten. If it is one, the charge absorbs the Kitten and waits as a pending defuse
 * until the player puts the Kitten back. Only {@link GameManager} uses it, so it is
 * package-private.
 */
final class BombSquadCharge {
    private enum State {
        NONE,
        ARMED,
        DEFUSE_PENDING
    }

    private static final String ALREADY_ARMED = "gameManager.bombSquad.alreadyArmed";

    private State state = State.NONE;

    /**
     * Checks that no charge is armed yet.
     *
     * @throws IllegalStateException if a charge is already armed
     */
    void requireNotArmed() {
        if (state == State.ARMED) {
            throw new IllegalStateException(ALREADY_ARMED);
        }
    }

    /** Arms the charge for the current player's next draw. */
    void arm() {
        state = State.ARMED;
    }

    /**
     * Returns whether a charge is armed.
     *
     * @return true if the next draw is protected
     */
    boolean isArmed() {
        return state == State.ARMED;
    }

    /** Drops an armed charge that was not needed. A pending defuse is kept. */
    void expire() {
        if (state == State.ARMED) {
            state = State.NONE;
        }
    }

    /** Turns an armed charge into a pending defuse when an Exploding Kitten is drawn. */
    void absorbKitten() {
        if (state == State.ARMED) {
            state = State.DEFUSE_PENDING;
        }
    }

    /**
     * Returns whether the charge is standing in for a Defuse card.
     *
     * @return true if a drawn Exploding Kitten can be put back without a Defuse card
     */
    boolean isDefusePending() {
        return state == State.DEFUSE_PENDING;
    }

    /** Uses up the pending defuse once the Exploding Kitten is back in the draw pile. */
    void usePendingDefuse() {
        state = State.NONE;
    }
}