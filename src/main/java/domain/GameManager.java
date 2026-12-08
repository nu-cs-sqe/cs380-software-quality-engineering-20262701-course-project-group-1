package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Runs a game: sets up players, hands and the draw pile, and handles playing cards.
 */
public class GameManager {

    private static final String PLAYER_COUNT_OUT_OF_RANGE = "gameManager.playerCount.outOfRange";
    private static final String PLAYER_NAME_BLANK = "gameManager.playerName.blank";
    private static final String NOT_STARTED = "gameManager.notStarted";
    private static final String NOT_OVER = "gameManager.notOver";
    private static final String NOT_IN_HAND = "gameManager.play.notInHand";
    private static final String MUST_FINISH_DRAWING = "gameManager.play.mustFinishDrawing";
    private static final String KITTEN_PENDING = "gameManager.kittenPending";
    private static final String NO_KITTEN = "gameManager.defuse.noKitten";
    private static final String INVALID_REINSERT_INDEX = "gameManager.defuse.invalidIndex";
    private static final String NOPE_ELIMINATED = "gameManager.nope.eliminated";
    private static final String CAT_SET_NEEDS_TWO = "gameManager.catSet.needTwoPlayers";
    private static final String CAT_SET_INCOMPLETE = "gameManager.catSet.incomplete";

    private static final int SEE_THE_FUTURE_COUNT = 3;
    private static final int GAMBLE_CHOICES = 2;
    private static final int FINAL_TWO = 2;

    private final List<Player> players = new ArrayList<>();
    private final List<Card> discardPile = new ArrayList<>();
    private final TurnManager turnManager = new TurnManager();
    private final Random random;
    private final CatCombo catCombo;
    private Deck deck;
    private NopeState nope = new NopeState();
    private BombSquadCharge bombSquad = new BombSquadCharge();

    /**
     * Creates a game manager that uses a new {@link Random} for shuffling and turn order.
     */
    public GameManager() {
        this(new Random());
    }

    GameManager(Random random) {
        this.random = random;
        this.catCombo = new CatCombo(random);
    }

    /**
     * Starts a new game: creates the players, deals starting hands and picks who goes first.
     *
     * @param playerNames the names of the players, 2 to 4 of them, none blank
     * @throws IllegalArgumentException if the number of players is out of range or a name is
     *     blank
     */
    public void startNewGame(List<String> playerNames) {
        validatePlayerNames(playerNames);
        players.clear();
        discardPile.clear();
        nope = new NopeState();
        bombSquad = new BombSquadCharge();
        for (String name : playerNames) {
            players.add(new Player(name));
        }
        deck = new StartingDeck(random).deal(players);
        turnManager.pickStart(players.size(), random);
    }

    public Player getCurrentPlayer() {
        return players.get(turnManager.getCurrentIndex());
    }

    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    /**
     * Returns a copy of the draw pile, top card first.
     *
     * @return the cards in the draw pile
     */
    public List<Card> getDrawPile() {
        return deck.getCards();
    }

    /**
     * Plays an Attack card from the current player's hand.
     *
     * <p>The card goes to the discard pile and the next player must take two turns, plus any
     * turns the current player still owed from an earlier attack. A Noped Attack has no effect.
     *
     * @throws IllegalStateException if the game has not started or the current player has no
     *     Attack card
     */
    public void playAttack() {
        if (playFromHand(CardType.ATTACK)) {
            endTurnWithoutDrawing(turnManager::attackNextPlayer);
        }
    }

    /**
     * Plays a Skip card from the current player's hand.
     *
     * <p>The card goes to the discard pile and one owed turn ends without drawing. A Noped Skip
     * has no effect.
     *
     * @throws IllegalStateException if the game has not started or the current player has no
     *     Skip card
     */
    public void playSkip() {
        if (playFromHand(CardType.SKIP)) {
            turnManager.cancelExtraDraw();
            endTurnWithoutDrawing(turnManager::endTurn);
        }
    }

    /**
     * Plays a Reverse card from the current player's hand.
     *
     * <p>The card goes to the discard pile, seating direction flips, and one owed turn ends
     * without drawing. A Noped Reverse has no effect.
     *
     * @throws IllegalStateException if the game has not started or the current player has no
     *     Reverse card
     */
    public void playReverse() {
        if (playFromHand(CardType.REVERSE)) {
            turnManager.reverseDirection();
            turnManager.cancelExtraDraw();
            endTurnWithoutDrawing(turnManager::endTurn);
        }
    }

    /**
     * Plays a Shuffle card from the current player's hand and shuffles the draw pile.
     *
     * <p>The current player keeps their turn. A Noped Shuffle has no effect.
     *
     * @throws IllegalStateException if the game has not started or the current player has no
     *     Shuffle card
     */
    public void playShuffle() {
        if (playFromHand(CardType.SHUFFLE)) {
            deck.shuffle();
        }
    }

    /**
     * Plays a Kitty Litter card from the current player's hand and moves the top card of the
     * draw pile to the bottom.
     *
     * <p>Nobody sees the moved card and the current player keeps their turn. A Noped Kitty
     * Litter has no effect.
     *
     * @throws IllegalStateException if the game has not started or the current player has no
     *     Kitty Litter card
     */
    public void playKittyLitter() {
        if (playFromHand(CardType.KITTY_LITTER)) {
            deck.addCard(deck.drawCard());
        }
    }

    /**
     * Plays a Bomb Squad Cat card from the current player's hand.
     *
     * <p>The card goes to the discard pile and arms a charge that protects the current player
     * on their next draw only. It cannot be Noped.
     *
     * @throws IllegalStateException if the game has not started or the current player has no
     *     Bomb Squad Cat card
     */
    public void playBombSquadCat() {
        bombSquad.requireNotArmed();
        playFromHand(CardType.BOMB_SQUAD_CAT);
        bombSquad.arm();
    }

    /**
     * Returns whether the current player has an armed Bomb Squad Cat charge.
     *
     * @return true if a charge is armed for the current player's next draw
     */
    public boolean isBombSquadArmed() {
        return bombSquad.isArmed();
    }

    /**
     * Plays a See the Future card from the current player's hand and shows them the top three
     * cards of the draw pile.
     *
     * <p>The draw pile is not changed and the current player keeps their turn.
     *
     * @return the top three cards of the draw pile, top card first, or an empty list if the
     *     card was Noped
     * @throws IllegalStateException if the game has not started or the current player has no
     *     See the Future card
     */
    public List<Card> playSeeTheFuture() {
        if (!playFromHand(CardType.SEE_THE_FUTURE)) {
            return new ArrayList<>();
        }
        return deck.peekTop(SEE_THE_FUTURE_COUNT);
    }

    /**
     * Draws the top card of the draw pile for the current player.
     *
     * <p>A normal card goes into the hand and the turn ends. An Exploding Kitten stays in the
     * hand if the player has a Defuse, and the turn waits for it to be played. Without a Defuse,
     * the player is eliminated, the Exploding Kitten goes to the discard pile, and the next
     * living player becomes current.
     *
     * @return the card that was drawn
     * @throws IllegalStateException if the game has not started
     */
    public Card drawCard() {
        requireStarted();
        requireNoKittenPending();
        Card card = deck.drawCard();
        if (card.getType() != CardType.EXPLODING_KITTEN) {
            keepDrawnCard(card);
        } else if (canDefuse()) {
            holdKittenForDefuse(card);
        } else {
            explodeCurrentPlayer(card);
        }
        return card;
    }

    /**
     * Plays a Defuse after the current player has drawn an Exploding Kitten.
     *
     * <p>The Defuse goes to the discard pile, the Exploding Kitten is put back into the draw pile
     * at the chosen index, and the turn ends the same way a normal draw does.
     *
     * @param reinsertIndex where to put the Exploding Kitten, from 0 (top) to the draw-pile size
     *     (bottom)
     * @throws IllegalStateException if the game has not started, the current player has no
     *     Exploding Kitten, or the current player has no Defuse
     * @throws IllegalArgumentException if {@code reinsertIndex} is out of range
     */
    public void playDefuse(int reinsertIndex) {
        requireStarted();
        Player current = getCurrentPlayer();
        requireKittenToDefuse(current);
        requireReinsertIndexInRange(reinsertIndex);
        Card kitten = current.removeCardOfType(CardType.EXPLODING_KITTEN);
        spendDefuse(current);
        deck.insertCardAt(kitten, reinsertIndex);
        turnManager.endTurn();
    }

    public List<Card> getDiscardPile() {
        return new ArrayList<>(discardPile);
    }

    /**
     * Returns how many turns the current player still owes.
     *
     * @return the number of turns remaining
     * @throws IllegalStateException if the game has not started
     */
    public int getTurnsRemaining() {
        requireStarted();
        return turnManager.getTurnsRemaining();
    }

    /**
     * Returns the seating direction: {@code +1} clockwise, {@code -1} counter-clockwise.
     *
     * @return the current direction
     * @throws IllegalStateException if the game has not started
     */
    public int getDirection() {
        requireStarted();
        return turnManager.getDirection();
    }

    /**
     * Plays a Gamble Cat from the current player's hand and flips a coin.
     *
     * <p>Lucky: the turn ends immediately without drawing, like a Skip. Unlucky: the turn only
     * ends after two draws in a row, and no cards can be played between them. A Noped Gamble
     * Cat has no effect.
     *
     * @return true if the turn ended
     * @throws IllegalStateException if the game has not started or the current player has no
     *     Gamble Cat
     */
    public boolean playGambleCat() {
        if (!playFromHand(CardType.GAMBLE_CAT)) {
            return false;
        }
        if (random.nextInt(GAMBLE_CHOICES) == 0) {
            endTurnWithoutDrawing(turnManager::endTurn);
            return true;
        }
        turnManager.addExtraDraw();
        return false;
    }

    /**
     * Returns whether the game has ended.
     *
     * @return true when at most one player is still alive
     * @throws IllegalStateException if the game has not started
     */
    public boolean isGameOver() {
        requireStarted();
        return alivePlayers().size() <= 1;
    }

    /**
     * Returns the only remaining living player.
     *
     * @return the winner
     * @throws IllegalStateException if the game has not started or is not over
     */
    public Player getWinner() {
        if (!isGameOver()) {
            throw new IllegalStateException(NOT_OVER);
        }
        return alivePlayers().get(0);
    }

    /**
     * Returns how many cards are left in the draw pile.
     *
     * @return the draw-pile size
     * @throws IllegalStateException if the game has not started
     */
    public int getDrawPileSize() {
        requireStarted();
        return deck.size();
    }

    /**
     * Plays all four special cats from the current player's hand to eliminate the only other
     * living player, which wins the game.
     *
     * <p>Only allowed when exactly two players are alive. The four cats go to the discard pile.
     *
     * @return the player who was eliminated
     * @throws IllegalStateException if the game has not started, the current player is between
     *     the two draws of an unlucky Gamble Cat, more than two players are alive, or the current
     *     player does not hold all four special cats
     */
    public Player playSpecialCatSet() {
        requireCanPlay();
        if (alivePlayers().size() != FINAL_TWO) {
            throw new IllegalStateException(CAT_SET_NEEDS_TWO);
        }
        Player current = getCurrentPlayer();
        for (CardType cat : GameRules.SPECIAL_CATS) {
            if (!current.hasCard(cat)) {
                throw new IllegalStateException(CAT_SET_INCOMPLETE);
            }
        }
        for (CardType cat : GameRules.SPECIAL_CATS) {
            discardPile.add(current.removeCardOfType(cat));
        }
        Player opponent = opponentOf(current);
        opponent.eliminate();
        return opponent;
    }

    /**
     * Plays a Nope from any living player's hand. A second Nope cancels the first.
     *
     * @param player the player who plays the Nope
     * @throws IllegalStateException if the game has not started, the player is eliminated, the
     *     current player is between the two draws of an unlucky Gamble Cat, or the player has no
     *     Nope
     */
    public void playNope(Player player) {
        requireStarted();
        if (!player.isAlive()) {
            throw new IllegalStateException(NOPE_ELIMINATED);
        }
        requireNoKittenPending();
        requireNotMidDraw();
        if (!player.hasCard(CardType.NOPE)) {
            throw new IllegalStateException(NOT_IN_HAND);
        }
        discardPile.add(player.removeCardOfType(CardType.NOPE));
        nope.toggle();
    }

    /**
     * Returns whether the next play will be cancelled by the Nopes played so far.
     *
     * @return true if an odd number of Nopes is waiting
     */
    public boolean isNoped() {
        return nope.isActive();
    }

    /**
     * Plays two matching regular cats to steal a random card from another living player.
     *
     * @param cat the cat type to play
     * @param target the player to steal from
     * @return the stolen card, or empty if nothing was stolen
     * @throws IllegalStateException if the game has not started
     */
    public Optional<Card> playCatPair(CardType cat, Player target) {
        Player current = startCatPlay(cat, CatCombo.Size.PAIR, target);
        if (!playTakesEffect()) {
            return Optional.empty();
        }
        return catCombo.stealRandom(current, target);
    }

    /**
     * Plays three matching regular cats to take a named card type from another living player.
     *
     * @param cat the cat type to play
     * @param target the player to take from
     * @param wanted the card type asked for
     * @return the card taken, or empty if the target had none
     * @throws IllegalStateException if the game has not started
     */
    public Optional<Card> playCatTriple(CardType cat, Player target, CardType wanted) {
        Player current = startCatPlay(cat, CatCombo.Size.TRIPLE, target);
        if (!playTakesEffect()) {
            return Optional.empty();
        }
        return catCombo.takeNamed(current, target, wanted);
    }

    /**
     * Returns whether the most recent play of a card that can be Noped was cancelled.
     *
     * <p>Ask this after the play, for example after {@link #playAttack()}. Only plays of cards
     * for which {@link CardType#isNopeable()} is true set it.
     *
     * @return true if that play was Noped and had no effect
     */
    public boolean wasLastPlayNoped() {
        return nope.wasLastPlayNoped();
    }

    private Player startCatPlay(CardType cat, CatCombo.Size size, Player target) {
        requireCanPlay();
        Player current = getCurrentPlayer();
        catCombo.requirePlayable(current, cat, size, target);
        discardPile.addAll(catCombo.removeCats(current, cat, size));
        return current;
    }

    private static void validatePlayerNames(List<String> playerNames) {
        if (playerNames.size() < GameRules.MIN_PLAYERS
                || playerNames.size() > GameRules.MAX_PLAYERS) {
            throw new IllegalArgumentException(PLAYER_COUNT_OUT_OF_RANGE);
        }
        for (String name : playerNames) {
            if (name.isBlank()) {
                throw new IllegalArgumentException(PLAYER_NAME_BLANK);
            }
        }
    }

    private void requireStarted() {
        if (players.isEmpty()) {
            throw new IllegalStateException(NOT_STARTED);
        }
    }

    private void requireNoKittenPending() {
        if (getCurrentPlayer().hasCard(CardType.EXPLODING_KITTEN)) {
            throw new IllegalStateException(KITTEN_PENDING);
        }
    }

    private void requireNotMidDraw() {
        if (turnManager.isMidDraw()) {
            throw new IllegalStateException(MUST_FINISH_DRAWING);
        }
    }

    private void keepDrawnCard(Card card) {
        bombSquad.expire();
        getCurrentPlayer().addCard(card);
        turnManager.endTurn();
    }

    private boolean canDefuse() {
        return bombSquad.isArmed() || getCurrentPlayer().hasCard(CardType.DEFUSE);
    }

    private void holdKittenForDefuse(Card kitten) {
        bombSquad.absorbKitten();
        getCurrentPlayer().addCard(kitten);
    }

    private void explodeCurrentPlayer(Card kitten) {
        getCurrentPlayer().eliminate();
        discardPile.add(kitten);
        turnManager.eliminateCurrentPlayer();
    }

    private void requireKittenToDefuse(Player current) {
        if (!current.hasCard(CardType.EXPLODING_KITTEN)) {
            throw new IllegalStateException(NO_KITTEN);
        }
        if (!bombSquad.isDefusePending() && !current.hasCard(CardType.DEFUSE)) {
            throw new IllegalStateException(NOT_IN_HAND);
        }
    }

    private void requireReinsertIndexInRange(int reinsertIndex) {
        if (reinsertIndex < 0 || reinsertIndex > deck.size()) {
            throw new IllegalArgumentException(INVALID_REINSERT_INDEX);
        }
    }

    private void spendDefuse(Player current) {
        if (bombSquad.isDefusePending()) {
            bombSquad.usePendingDefuse();
        } else {
            discardPile.add(current.removeCardOfType(CardType.DEFUSE));
        }
    }

    private List<Player> alivePlayers() {
        List<Player> alive = new ArrayList<>();
        for (Player player : players) {
            if (player.isAlive()) {
                alive.add(player);
            }
        }
        return alive;
    }

    private boolean playFromHand(CardType type) {
        requireCanPlay();
        Player current = getCurrentPlayer();
        if (!current.hasCard(type)) {
            throw new IllegalStateException(NOT_IN_HAND);
        }
        discardPile.add(current.removeCardOfType(type));
        return playTakesEffect();
    }

    private void requireCanPlay() {
        requireStarted();
        requireNoKittenPending();
        requireNotMidDraw();
    }

    private boolean playTakesEffect() {
        nope.resolvePlay();
        return !nope.wasLastPlayNoped();
    }

    private Player opponentOf(Player current) {
        List<Player> others = alivePlayers();
        others.remove(current);
        return others.get(0);
    }

    private void endTurnWithoutDrawing(Runnable passTurn) {
        bombSquad.expire();
        passTurn.run();
    }

    // Used in GameManagerTest to put a known card on top of the draw pile
    void placeOnTopOfDrawPile(Card card) {
        deck.insertCardAt(card, 0);
    }
}
