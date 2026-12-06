package domain;

/**
 * Whether a Nope is waiting to cancel the next play, and whether the last play was cancelled.
 *
 * <p>Each Nope played flips the pending state, so a Nope on a Nope cancels the first one. When a
 * play resolves, the pending state is recorded as that play's result and cleared. Only
 * {@link GameManager} uses it, so it is package-private.
 */
final class NopeState {
    private boolean active;
    private boolean lastPlayNoped;

    /** Records one Nope being played. */
    void toggle() {
        active = !active;
    }

    /**
     * Returns whether the next play will be cancelled.
     *
     * @return true if an odd number of Nopes is waiting
     */
    boolean isActive() {
        return active;
    }

    /**
     * Returns whether the most recently resolved play was cancelled by a Nope.
     *
     * @return true if the last play was Noped
     */
    boolean wasLastPlayNoped() {
        return lastPlayNoped;
    }

    /** Resolves a play: records whether it was cancelled, and clears the pending Nopes. */
    void resolvePlay() {
        lastPlayNoped = active;
        active = false;
    }
}