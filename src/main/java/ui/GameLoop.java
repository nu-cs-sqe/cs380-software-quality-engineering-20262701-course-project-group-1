package ui;

import domain.Card;
import domain.CardType;
import domain.GameManager;
import domain.GameRules;
import domain.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;
import java.util.function.Supplier;

/**
 * Drives a hotseat terminal game using {@link GameManager} and {@link TerminalPrinting}.
 */
public class GameLoop {

    private static final String QUIT = "q";
    private static final String DRAW = "d";
    private static final int PAIR = 2;
    private static final int TRIPLE = 3;

    private final GameManager gameManager;
    private final TerminalPrinting printer;
    private final Scanner in;

    /**
     * Creates a game loop.
     *
     * @param gameManager the game rules and state
     * @param printer terminal output
     * @param in player input
     */
    public GameLoop(GameManager gameManager, TerminalPrinting printer, Scanner in) {
        this.gameManager = gameManager;
        this.printer = printer;
        this.in = in;
    }

    /**
     * Collects player names, then runs turns until the game ends or the user quits.
     */
    public void run() {
        if (!startFromInput()) {
            return;
        }
        runTurns();
    }

    void runTurns() {
        while (!gameManager.isGameOver()) {
            if (!playTurn()) {
                return;
            }
        }
        printer.printWinner(gameManager.getWinner());
    }

    boolean startFromInput() {
        OptionalInt count = readPlayerCount();
        if (count.isEmpty()) {
            return false;
        }
        Optional<List<String>> names = readPlayerNames(count.getAsInt());
        return names.isPresent() && startGame(names.get());
    }

    private OptionalInt readPlayerCount() {
        printer.printMessage("gameLoop.enterPlayerCount");
        if (!in.hasNextInt()) {
            printer.printMessage("gameLoop.invalidPlayerCount");
            return OptionalInt.empty();
        }
        int count = in.nextInt();
        in.nextLine();
        if (count < GameRules.MIN_PLAYERS || count > GameRules.MAX_PLAYERS) {
            printer.printMessage("gameLoop.invalidPlayerCount");
            return OptionalInt.empty();
        }
        return OptionalInt.of(count);
    }

    private Optional<List<String>> readPlayerNames(int count) {
        List<String> names = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            printer.printMessage("gameLoop.enterPlayerName", i);
            if (!in.hasNextLine()) {
                printer.printMessage("gameLoop.missingPlayerName");
                return Optional.empty();
            }
            names.add(in.nextLine());
        }
        return Optional.of(names);
    }

    private boolean startGame(List<String> names) {
        try {
            gameManager.startNewGame(names);
        } catch (IllegalArgumentException ex) {
            printer.printMessage(ex.getMessage());
            return false;
        }
        printer.printSetup(gameManager.getPlayers(), gameManager.getCurrentPlayer());
        return true;
    }

    private boolean playTurn() {
        Player current = gameManager.getCurrentPlayer();
        List<Card> hand = current.getHand();
        showTurn(current, hand);
        if (!in.hasNextLine()) {
            return false;
        }
        String line = in.nextLine().trim();
        if (line.equalsIgnoreCase(QUIT)) {
            return false;
        }
        String seatName = current.getName();
        if (line.equalsIgnoreCase(DRAW)) {
            drawForCurrentPlayer();
        } else {
            playCardAt(line, hand);
        }
        pauseForHotseat(seatName);
        return true;
    }

    private void showTurn(Player current, List<Card> hand) {
        printer.printTurn(
                current, gameManager.getTurnsRemaining(), gameManager.getDrawPileSize());
        if (gameManager.isBombSquadArmed()) {
            printer.printMessage("gameLoop.bombSquadArmed");
        }
        printer.printDiscardTop(gameManager.getDiscardPile());
        printer.printHand(hand);
        printer.printMessage("gameLoop.turnPrompt");
    }

    private void playCardAt(String line, List<Card> hand) {
        OptionalInt index = parseNumber(line);
        if (index.isEmpty()) {
            printer.printMessage("gameLoop.invalidInput");
            return;
        }
        if (index.getAsInt() < 0 || index.getAsInt() >= hand.size()) {
            printer.printMessage("gameLoop.invalidCardIndex");
            return;
        }
        CardType type = hand.get(index.getAsInt()).getType();
        if (type.isRegularCat()) {
            playCats(type);
            return;
        }
        if (type.isNopeable()) {
            offerNopes();
        }
        playAction(type);
    }

    private static OptionalInt parseNumber(String line) {
        try {
            return OptionalInt.of(Integer.parseInt(line));
        } catch (NumberFormatException ex) {
            return OptionalInt.empty();
        }
    }

    private void pauseForHotseat(String previousName) {
        if (gameManager.isGameOver()) {
            return;
        }
        Player current = gameManager.getCurrentPlayer();
        if (current.getName().equals(previousName)) {
            return;
        }
        printer.printMessage("gameLoop.passDevice", current.getName());
        if (in.hasNextLine()) {
            in.nextLine();
        }
    }

    private void playCats(CardType cat) {
        OptionalInt count = readCatCount(cat);
        if (count.isEmpty()) {
            return;
        }
        Optional<Player> target = readTarget();
        if (target.isEmpty()) {
            return;
        }
        if (count.getAsInt() == PAIR) {
            resolveCatPlay(cat, () -> gameManager.playCatPair(cat, target.get()));
            return;
        }
        Optional<CardType> wanted = readWantedCard();
        wanted.ifPresent(card -> resolveCatPlay(
                cat, () -> gameManager.playCatTriple(cat, target.get(), card)));
    }

    private OptionalInt readCatCount(CardType cat) {
        printer.printMessage("gameLoop.catCountPrompt");
        String count = nextLineOrEmpty();
        if (!count.equals(String.valueOf(PAIR)) && !count.equals(String.valueOf(TRIPLE))) {
            printer.printMessage("gameLoop.invalidInput");
            return OptionalInt.empty();
        }
        int needed = Integer.parseInt(count);
        if (gameManager.getCurrentPlayer().countOf(cat) < needed) {
            printer.printMessage("gameLoop.catNeedMore", needed, cat);
            return OptionalInt.empty();
        }
        return OptionalInt.of(needed);
    }

    private Optional<Player> readTarget() {
        printer.printMessage("gameLoop.stealFromWhom");
        Optional<Player> named = playerNamed(nextLineOrEmpty());
        if (named.isEmpty() || named.get() == gameManager.getCurrentPlayer()
                || !named.get().isAlive()) {
            printer.printMessage("gameLoop.pickAnotherPlayer");
            return Optional.empty();
        }
        return named;
    }

    private Optional<CardType> readWantedCard() {
        printer.printMessage("gameLoop.whichCard");
        Optional<CardType> wanted = cardTypeNamed(nextLineOrEmpty());
        if (wanted.isEmpty()) {
            printer.printMessage("gameLoop.noSuchCard");
        }
        return wanted;
    }

    private void resolveCatPlay(CardType cat, Supplier<Optional<Card>> play) {
        offerNopes();
        try {
            reportSteal(cat, play.get());
        } catch (IllegalStateException ex) {
            printer.printMessage(ex.getMessage());
        }
    }

    private void reportSteal(CardType cat, Optional<Card> stolen) {
        if (gameManager.wasLastPlayNoped()) {
            printer.printMessage("gameLoop.cardNoped", cat);
        } else if (stolen.isPresent()) {
            printer.printMessage("gameLoop.stole", stolen.get().getType());
        } else {
            printer.printMessage("gameLoop.nothingToSteal");
        }
    }

    private String nextLineOrEmpty() {
        if (!in.hasNextLine()) {
            return "";
        }
        return in.nextLine().trim();
    }

    private Optional<Player> playerNamed(String name) {
        for (Player player : gameManager.getPlayers()) {
            if (player.getName().equals(name)) {
                return Optional.of(player);
            }
        }
        return Optional.empty();
    }

    private Optional<CardType> cardTypeNamed(String name) {
        for (CardType type : CardType.values()) {
            if (type.name().equals(name) || printer.cardName(type).equals(name)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    private void offerNopes() {
        while (someoneHoldsNope()) {
            printer.printMessage("gameLoop.nopePrompt");
            if (!in.hasNextLine()) {
                return;
            }
            String name = in.nextLine().trim();
            if (name.isEmpty()) {
                return;
            }
            playNopeFor(name);
        }
    }

    private boolean someoneHoldsNope() {
        for (Player player : gameManager.getPlayers()) {
            if (player.isAlive() && player.hasCard(CardType.NOPE)) {
                return true;
            }
        }
        return false;
    }

    private void playNopeFor(String name) {
        for (Player player : gameManager.getPlayers()) {
            if (player.getName().equals(name)) {
                try {
                    gameManager.playNope(player);
                    printer.printMessage("gameLoop.playedNope", name);
                } catch (IllegalStateException ex) {
                    printer.printMessage(ex.getMessage());
                }
                return;
            }
        }
        printer.printMessage("gameLoop.noSuchPlayer");
    }

    private void playAction(CardType type) {
        try {
            playActionCard(type);
            if (type.isNopeable() && gameManager.wasLastPlayNoped()) {
                printer.printMessage("gameLoop.cardNoped", type);
            }
        } catch (IllegalStateException ex) {
            printer.printMessage(ex.getMessage());
        }
    }

    private void playActionCard(CardType type) {
        switch (type) {
            case ATTACK:
                gameManager.playAttack();
                break;
            case SKIP:
                gameManager.playSkip();
                break;
            case REVERSE:
                gameManager.playReverse();
                break;
            case SHUFFLE:
                gameManager.playShuffle();
                break;
            case KITTY_LITTER:
                playKittyLitter();
                break;
            case BOMB_SQUAD_CAT:
                playBombSquadCat();
                break;
            case SEE_THE_FUTURE:
                printer.printSeeTheFuture(gameManager.playSeeTheFuture());
                break;
            case GAMBLE_CAT:
                playGambleCat();
                break;
            case SPECIAL_CAT_1:
            case SPECIAL_CAT_2:
            case SPECIAL_CAT_3:
            case SPECIAL_CAT_4:
                printer.printEliminated(gameManager.playSpecialCatSet());
                break;
            default:
                printer.printMessage("gameLoop.cannotPlayNow");
                break;
        }
    }

    private void playKittyLitter() {
        gameManager.playKittyLitter();
        if (!gameManager.wasLastPlayNoped()) {
            printer.printMessage("gameLoop.kittyLitterMoved");
        }
    }

    private void playBombSquadCat() {
        gameManager.playBombSquadCat();
        printer.printMessage("gameLoop.bombSquadArmed");
    }

    private void playGambleCat() {
        boolean turnEnded = gameManager.playGambleCat();
        if (!gameManager.wasLastPlayNoped()) {
            printer.printGambleResult(turnEnded);
        }
    }

    private void drawForCurrentPlayer() {
        Player beforeDraw = gameManager.getCurrentPlayer();
        Card drawn = gameManager.drawCard();
        printer.printMessage("gameLoop.drew", drawn.getType());
        if (drawn.getType() != CardType.EXPLODING_KITTEN) {
            return;
        }
        if (!beforeDraw.isAlive()) {
            printer.printEliminated(beforeDraw);
            return;
        }
        resolveDefuse();
    }

    private void resolveDefuse() {
        boolean defused = false;
        while (!defused) {
            printer.printMessage("gameLoop.reinsertPrompt", gameManager.getDrawPileSize());
            if (!in.hasNextLine()) {
                return;
            }
            defused = tryDefuseAt(in.nextLine().trim());
        }
    }

    private boolean tryDefuseAt(String line) {
        OptionalInt index = parseNumber(line);
        if (index.isEmpty()) {
            printer.printMessage("gameLoop.invalidInput");
            return false;
        }
        try {
            gameManager.playDefuse(index.getAsInt());
            return true;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            printer.printMessage(ex.getMessage());
            return false;
        }
    }


}
