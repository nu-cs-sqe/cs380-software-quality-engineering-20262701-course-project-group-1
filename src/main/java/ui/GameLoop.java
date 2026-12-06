package ui;

import domain.Card;
import domain.CardType;
import domain.GameManager;
import domain.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Drives a hotseat terminal game using {@link GameManager} and {@link TerminalPrinting}.
 */
public class GameLoop {

    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 4;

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
        printer.printMessage("gameLoop.enterPlayerCount");
        if (!in.hasNextInt()) {
            printer.printMessage("gameLoop.invalidPlayerCount");
            return false;
        }
        int count = in.nextInt();
        in.nextLine();
        if (count < MIN_PLAYERS || count > MAX_PLAYERS) {
            printer.printMessage("gameLoop.invalidPlayerCount");
            return false;
        }
        List<String> names = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            printer.printMessage("gameLoop.enterPlayerName", i);
            if (!in.hasNextLine()) {
                printer.printMessage("gameLoop.missingPlayerName");
                return false;
            }
            names.add(in.nextLine());
        }
        try {
            gameManager.startNewGame(names);
        } catch (IllegalArgumentException ex) {
            printer.printMessage(ex.getMessage());
            return false;
        }
        Player current = gameManager.getCurrentPlayer();
        printer.printSetup(gameManager.getPlayers(), current);
        return true;
    }

    private boolean playTurn() {
        Player current = gameManager.getCurrentPlayer();
        printer.printTurn(
                current, gameManager.getTurnsRemaining(), gameManager.getDrawPile().size());
        if (gameManager.isBombSquadArmed()) {
            printer.printMessage("gameLoop.bombSquadArmed");
        }
        printer.printDiscardTop(gameManager.getDiscardPile());
        List<Card> hand = current.getHand();
        printer.printHand(hand);
        printer.printMessage("gameLoop.turnPrompt");
        if (!in.hasNextLine()) {
            return false;
        }
        String line = in.nextLine().trim();
        if (line.equalsIgnoreCase("q")) {
            return false;
        }
        if (line.equalsIgnoreCase("d")) {
            String seatName = current.getName();
            drawForCurrentPlayer();
            pauseForHotseat(seatName);
            return true;
        }
        int index;
        try {
            index = Integer.parseInt(line);
        } catch (NumberFormatException ex) {
            printer.printMessage("gameLoop.invalidInput");
            return true;
        }
        if (index < 0 || index >= hand.size()) {
            printer.printMessage("gameLoop.invalidCardIndex");
            return true;
        }
        String seatName = current.getName();
        CardType type = hand.get(index).getTypeofCard();
        if (isRegularCat(type)) {
            playCats(type);
        } else {
            if (isNopeable(type)) {
                offerNopes();
            }
            playHandIndex(type);
        }
        pauseForHotseat(seatName);
        return true;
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

    private static boolean isRegularCat(CardType type) {
        return type == CardType.TACOCAT
                || type == CardType.CATTERMELON
                || type == CardType.BEARD_CAT
                || type == CardType.HAIRY_POTATO_CAT;
    }

    private void playCats(CardType cat) {
        printer.printMessage("gameLoop.catCountPrompt");
        String count = nextLineOrEmpty();
        if (!count.equals("2") && !count.equals("3")) {
            printer.printMessage("gameLoop.invalidInput");
            return;
        }
        int needed = Integer.parseInt(count);
        if (countInHand(gameManager.getCurrentPlayer(), cat) < needed) {
            printer.printMessage("gameLoop.catNeedMore", needed, cat);
            return;
        }
        printer.printMessage("gameLoop.stealFromWhom");
        Optional<Player> named = playerNamed(nextLineOrEmpty());
        if (named.isEmpty() || named.get() == gameManager.getCurrentPlayer()
                || !named.get().isAlive()) {
            printer.printMessage("gameLoop.pickAnotherPlayer");
            return;
        }
        Player target = named.get();
        Optional<CardType> wanted = Optional.empty();
        if (needed == 3) {
            printer.printMessage("gameLoop.whichCard");
            wanted = cardTypeNamed(nextLineOrEmpty());
            if (wanted.isEmpty()) {
                printer.printMessage("gameLoop.noSuchCard");
                return;
            }
        }
        offerNopes();
        boolean noped = gameManager.isNoped();
        try {
            Optional<Card> stolen = needed == 3
                    ? gameManager.playCatTriple(cat, target, wanted.get())
                    : gameManager.playCatPair(cat, target);
            if (noped) {
                printer.printMessage("gameLoop.cardNoped", cat);
            } else if (stolen.isPresent()) {
                printer.printMessage("gameLoop.stole", stolen.get().getTypeofCard());
            } else {
                printer.printMessage("gameLoop.nothingToSteal");
            }
        } catch (IllegalStateException ex) {
            printer.printMessage(ex.getMessage());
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

    private static int countInHand(Player player, CardType type) {
        int count = 0;
        for (Card card : player.getHand()) {
            if (card.getTypeofCard() == type) {
                count++;
            }
        }
        return count;
    }

    private static boolean isNopeable(CardType type) {
        return type == CardType.ATTACK
                || type == CardType.SKIP
                || type == CardType.SHUFFLE
                || type == CardType.SEE_THE_FUTURE
                || type == CardType.GAMBLE_CAT
                || type == CardType.KITTY_LITTER;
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

    private void playHandIndex(CardType type) {
        boolean noped = gameManager.isNoped();
        try {
            switch (type) {
                case ATTACK:
                    gameManager.playAttack();
                    break;
                case SKIP:
                    gameManager.playSkip();
                    break;
                case SHUFFLE:
                    gameManager.playShuffle();
                    break;
                case KITTY_LITTER:
                    gameManager.playKittyLitter();
                    if (!noped) {
                        printer.printMessage("gameLoop.kittyLitterMoved");
                    }
                    break;
                case BOMB_SQUAD_CAT:
                    gameManager.playBombSquadCat();
                    printer.printMessage("gameLoop.bombSquadArmed");
                    break;
                case SEE_THE_FUTURE:
                    List<Card> seen = gameManager.playSeeTheFuture();
                    printer.printSeeTheFuture(seen);
                    break;
                case GAMBLE_CAT:
                    boolean turnEnded = gameManager.playGambleCat();
                    if (!noped) {
                        printer.printGambleResult(turnEnded);
                    }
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
            if (noped) {
                printer.printMessage("gameLoop.cardNoped", type);
            }
        } catch (IllegalStateException ex) {
            printer.printMessage(ex.getMessage());
        }
    }

    private void drawForCurrentPlayer() {
        Player beforeDraw = gameManager.getCurrentPlayer();
        Card drawn = gameManager.drawCard();
        printer.printMessage("gameLoop.drew", drawn.getTypeofCard());
        if (drawn.getTypeofCard() != CardType.EXPLODING_KITTEN) {
            return;
        }
        if (!beforeDraw.isAlive()) {
            printer.printEliminated(beforeDraw);
            return;
        }
        resolveDefuse();
    }

    private void resolveDefuse() {
        while (true) {
            int maxIndex = gameManager.getDrawPile().size();
            printer.printMessage("gameLoop.reinsertPrompt", maxIndex);
            if (!in.hasNextLine()) {
                return;
            }
            String line = in.nextLine().trim();
            int index;
            try {
                index = Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                printer.printMessage("gameLoop.invalidInput");
                continue;
            }
            try {
                gameManager.playDefuse(index);
                return;
            } catch (IllegalArgumentException | IllegalStateException ex) {
                printer.printMessage(ex.getMessage());
            }
        }
    }


}
