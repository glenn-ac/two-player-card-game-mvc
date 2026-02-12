package sanguine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/**
 * Tests for the Player class.
 */
public class PlayerTests {

  private Card createTestCard(String name, int cost, int value) {
    char[][] influence = {
        {'X', 'I', 'X', 'I', 'X'},
        {'I', 'X', 'I', 'X', 'I'},
        {'X', 'I', 'C', 'I', 'X'},
        {'I', 'X', 'I', 'X', 'I'},
        {'X', 'I', 'X', 'I', 'X'}
    };
    return new Card(name, cost, value, influence);
  }

  // valid player creation with hand drawing
  @Test
  public void testValidPlayerCreation() {
    List<Card> deck = new ArrayList<>();
    String[] names = {"Archer", "Knight", "Mage", "Rogue", "Paladin", "Wizard",
        "Cleric", "Ranger", "Bard", "Monk", "Druid", "Warlock",
        "Sorcerer", "Fighter", "Barbarian", "Assassin", "Shaman", "Necromancer"};
    for (int i = 0; i < 18; i++) {
      deck.add(createTestCard(names[i], (i % 3) + 1, (i % 5) + 2));
    }
    Player player = new Player(Player.Color.RED, deck, 6);
    assertEquals(Player.Color.RED, player.getColor());
    assertEquals(6, player.currentHand().size());
  }

  // drawCard increases hand size
  @Test
  public void testDrawCard() {
    List<Card> deck = new ArrayList<>();
    for (int i = 0; i < 21; i++) {
      deck.add(createTestCard("Beast" + i, (i % 3) + 1, i + 3));
    }
    Player player = new Player(Player.Color.BLUE, deck, 4);
    assertEquals(4, player.currentHand().size());
    player.drawCard();
    assertEquals(5, player.currentHand().size());
  }

  // playsCard removes card from hand
  @Test
  public void testPlaysCard() {
    List<Card> deck = new ArrayList<>();
    String[] creatures = {"Griffin", "Phoenix", "Hydra", "Chimera", "Manticore", "Pegasus",
        "Minotaur", "Cyclops", "Kraken", "Sphinx", "Basilisk", "Wyvern"};
    for (int i = 0; i < 12; i++) {
      deck.add(createTestCard(creatures[i], 2, i + 4));
    }
    Player player = new Player(Player.Color.RED, deck, 3);
    Card cardToPlay = player.currentHand().get(0);
    assertEquals(3, player.currentHand().size());
    player.playsCard(cardToPlay);
    assertEquals(2, player.currentHand().size());
    assertFalse(player.currentHand().contains(cardToPlay));
  }

  // invalid deck throws exception
  @Test(expected = IllegalArgumentException.class)
  public void testNullDeck() {
    new Player(Player.Color.RED, null, 3);
  }

  // starting hand size too large throws exception
  @Test(expected = IllegalArgumentException.class)
  public void testStartingHandSizeTooLarge() {
    List<Card> deck = new ArrayList<>();
    for (int i = 0; i < 24; i++) {
      deck.add(createTestCard("Element" + i, 3, i + 1));
    }
    new Player(Player.Color.BLUE, deck, 9);
  }

  // currentHand returns unmodifiable list
  @Test(expected = UnsupportedOperationException.class)
  public void testCurrentHandReturnsUnmodifiableList() {
    List<Card> deck = new ArrayList<>();
    for (int i = 0; i < 27; i++) {
      deck.add(createTestCard("Spirit" + i, (i % 3) + 1, i * 2 + 1));
    }
    Player player = new Player(Player.Color.BLUE, deck, 7);
    player.currentHand().add(createTestCard("Demon", 2, 10));
  }
}
