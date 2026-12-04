package ui;

import domain.Card;
import domain.CardType;
import domain.Player;
import java.io.PrintStream;
import java.util.List;
import java.util.Locale;

/**
 * Terminal output for Exploding Kittens session.
 */
public class TerminalPrinting {

    private final PrintStream out;
    private final Messages messages;

    /**
     * Creates a printer that shows English text.
     *
     * @param out where to print
     */
    public TerminalPrinting(PrintStream out) {
        this(out, new Messages(Locale.ENGLISH));
    }

    /**
     * Creates a printer that shows text in the given language.
     *
     * @param out where to print
     * @param messages the text for the chosen language
     */
    public TerminalPrinting(PrintStream out, Messages messages) {
        this.out = out;
        this.messages = messages;
    }

    /**
     * Prints each player's alive status and whose turn it is.
     *
     * @param players the seated players
     * @param currentPlayer the player whose turn it is
     */
    public void printSetup(List<Player> players, Player currentPlayer) {
        for (Player player : players) {
            if (player.isAlive()) {
                out.println(messages.get("terminal.playerAlive", player.getName()));
            } else {
                out.println(messages.get("terminal.playerEliminated", player.getName()));
            }
        }
        out.println(messages.get("terminal.currentTurn", currentPlayer.getName()));
    }

    /**
     * Prints the current turn banner.
     *
     * @param current the current player
     * @param turnsRemaining how many turns that player still owes
     * @param drawPileSize how many cards remain in the draw pile
     */
    public void printTurn(Player current, int turnsRemaining, int drawPileSize) {
        out.println(messages.get("terminal.turn", current.getName()));
        out.println(messages.get("terminal.turnsRemaining", turnsRemaining));
        out.println(messages.get("terminal.drawPileSize", drawPileSize));
    }

    /**
     * Prints a numbered hand, or an empty-hand line.
     *
     * @param hand the cards to show
     */
    public void printHand(List<Card> hand) {
        if (hand.isEmpty()) {
            out.println(messages.get("terminal.handEmpty"));
            return;
        }
        for (int i = 0; i < hand.size(); i++) {
            out.println(messages.get("terminal.handCard", i, hand.get(i).getTypeofCard()));
        }
    }

    /**
     * Prints the top of the discard pile, or that it is empty.
     *
     * @param discardPile the discard pile, top last
     */
    public void printDiscardTop(List<Card> discardPile) {
        if (discardPile.isEmpty()) {
            out.println(messages.get("terminal.discardEmpty"));
            return;
        }
        Card top = discardPile.get(discardPile.size() - 1);
        out.println(messages.get("terminal.discardTop", top.getTypeofCard()));
    }

    /**
     * Prints the cards revealed by See the Future.
     *
     * @param topCards top of the draw pile first
     */
    public void printSeeTheFuture(List<Card> topCards) {
        out.println(messages.get("terminal.seeTheFuture"));
        if (topCards.isEmpty()) {
            out.println(messages.get("terminal.noCards"));
            return;
        }
        for (int i = 0; i < topCards.size(); i++) {
            out.println(messages.get(
                    "terminal.futureCard", i + 1, topCards.get(i).getTypeofCard()));
        }
    }

    /**
     * Prints that a player was eliminated.
     *
     * @param player the eliminated player
     */
    public void printEliminated(Player player) {
        out.println(messages.get("terminal.playerEliminated", player.getName()));
    }

    /**
     * Prints the winner.
     *
     * @param winner the winning player
     */
    public void printWinner(Player winner) {
        out.println(messages.get("terminal.winner", winner.getName()));
    }

    /**
     * Prints the text for a key in the chosen language. Text that is not a key is printed as is.
     *
     * @param key the message key
     * @param args values for the placeholders, in order
     */
    public void printMessage(String key, Object... args) {
        out.println(messages.get(key, args));
    }

    /**
     * Prints the outcome of a Gamble Cat coin flip.
     *
     * @param turnEnded true if the flip was lucky and the turn ended without drawing
     */
    public void printGambleResult(boolean turnEnded) {
        if (turnEnded) {
            out.println(messages.get("terminal.gambleLucky"));
        } else {
            out.println(messages.get("terminal.gambleUnlucky"));
        }
    }

    /**
     * Returns the name of a card in the chosen language.
     *
     * @param type the card type
     * @return the card name shown to players
     */
    public String cardName(CardType type) {
        return messages.cardName(type);
    }
}
