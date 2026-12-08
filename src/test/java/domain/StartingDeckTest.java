package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class StartingDeckTest {

    private static Random alwaysFirst() {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };
    }

    private static List<Player> players(int count) {
        List<Player> players = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            players.add(new Player("P" + i));
        }
        return players;
    }

    private static int countType(List<Card> cards, CardType type) {
        int count = 0;
        for (Card card : cards) {
            if (card.getType() == type) {
                count++;
            }
        }
        return count;
    }

    private static List<Card> handsAndPile(List<Player> players, Deck pile) {
        List<Card> all = new ArrayList<>(pile.getCards());
        for (Player player : players) {
            all.addAll(player.getHand());
        }
        return all;
    }

    @Test
    void deal_twoPlayers_eachHandHasSixCardsWithOneDefuse() {
        List<Player> players = players(2);

        new StartingDeck(new Random()).deal(players);

        for (Player player : players) {
            List<Card> hand = player.getHand();
            assertEquals(6, hand.size());
            assertEquals(1, countType(hand, CardType.DEFUSE));
            assertEquals(0, countType(hand, CardType.EXPLODING_KITTEN));
        }
    }

    @Test
    void deal_twoPlayers_pileHasOneKittenFourDefusesAndEachSpecialCat() {
        List<Player> players = players(2);

        Deck pile = new StartingDeck(new Random()).deal(players);

        List<Card> cards = pile.getCards();
        assertEquals(1, countType(cards, CardType.EXPLODING_KITTEN));
        assertEquals(4, countType(cards, CardType.DEFUSE));
        for (CardType cat : GameRules.SPECIAL_CATS) {
            assertEquals(1, countType(cards, cat));
        }
        assertEquals(57, cards.size());
    }

    @Test
    void deal_fourPlayers_pileHasThreeKittensAndTwoDefuses() {
        List<Player> players = players(4);

        Deck pile = new StartingDeck(new Random()).deal(players);

        List<Card> cards = pile.getCards();
        assertEquals(3, countType(cards, CardType.EXPLODING_KITTEN));
        assertEquals(2, countType(cards, CardType.DEFUSE));
        assertEquals(47, cards.size());
    }

    @Test
    void deal_fourPlayers_noHandHasSpecialCatOrKitten() {
        List<Player> players = players(4);

        new StartingDeck(new Random()).deal(players);

        for (Player player : players) {
            List<Card> hand = player.getHand();
            assertEquals(6, hand.size());
            assertEquals(0, countType(hand, CardType.EXPLODING_KITTEN));
            for (CardType cat : GameRules.SPECIAL_CATS) {
                assertEquals(0, countType(hand, cat));
            }
        }
    }

    @Test
    void deal_threePlayers_handsAndPileHoldTheFullSupply() {
        List<Player> players = players(3);

        Deck pile = new StartingDeck(new Random()).deal(players);

        List<Card> all = handsAndPile(players, pile);
        assertEquals(10, countType(all, CardType.SEE_THE_FUTURE));
        assertEquals(5, countType(all, CardType.ATTACK));
        assertEquals(4, countType(all, CardType.SKIP));
        assertEquals(4, countType(all, CardType.REVERSE));
        assertEquals(5, countType(all, CardType.SHUFFLE));
        assertEquals(4, countType(all, CardType.GAMBLE_CAT));
        assertEquals(4, countType(all, CardType.NOPE));
        assertEquals(4, countType(all, CardType.KITTY_LITTER));
        assertEquals(2, countType(all, CardType.BOMB_SQUAD_CAT));
        for (CardType cat : GameRules.REGULAR_CATS) {
            assertEquals(4, countType(all, cat));
        }
        assertEquals(6, countType(all, CardType.DEFUSE));
        assertEquals(2, countType(all, CardType.EXPLODING_KITTEN));
    }

    @Test
    void deal_randomFirst_shufflesBeforeDealing() {
        List<Player> players = players(2);

        new StartingDeck(alwaysFirst()).deal(players);

        assertEquals(1, countType(players.get(1).getHand(), CardType.ATTACK));
    }

    @Test
    void deal_randomFirst_shufflesAfterAddingKittensAndSpecialCats() {
        List<Player> players = players(2);

        Deck pile = new StartingDeck(alwaysFirst()).deal(players);

        List<Card> cards = pile.getCards();
        assertEquals(CardType.ATTACK, cards.get(cards.size() - 1).getType());
    }
}
