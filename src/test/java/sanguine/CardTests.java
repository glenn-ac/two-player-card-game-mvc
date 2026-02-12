package sanguine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

/**
 * Tests for the Card class.
 */
public class CardTests {

  // valid card creation with getters
  @Test
  public void testValidCardCreation() {
    char[][] influence = {
        {'X', 'X', 'I', 'X', 'X'},
        {'X', 'I', 'X', 'I', 'X'},
        {'I', 'X', 'C', 'X', 'I'},
        {'X', 'I', 'X', 'I', 'X'},
        {'X', 'X', 'I', 'X', 'X'}
    };
    Card card = new Card("Phoenix", 2, 7, influence);
    assertEquals("Phoenix", card.getName());
    assertEquals(2, card.getCost());
    assertEquals(7, card.getValue());
  }

  // invalid inputs throw exceptions
  @Test(expected = IllegalArgumentException.class)
  public void testInvalidCardName() {
    char[][] influence = {
        {'I', 'X', 'X', 'X', 'I'},
        {'X', 'I', 'X', 'I', 'X'},
        {'X', 'X', 'C', 'X', 'X'},
        {'X', 'I', 'X', 'I', 'X'},
        {'I', 'X', 'X', 'X', 'I'}
    };
    new Card(null, 3, 5, influence);
  }

  // equals method with identical cards
  @Test
  public void testEqualsIdenticalCards() {
    char[][] influence1 = {
        {'X', 'I', 'X', 'I', 'X'},
        {'X', 'X', 'X', 'X', 'X'},
        {'I', 'X', 'C', 'X', 'I'},
        {'X', 'X', 'X', 'X', 'X'},
        {'X', 'I', 'X', 'I', 'X'}
    };
    char[][] influence2 = {
        {'X', 'I', 'X', 'I', 'X'},
        {'X', 'X', 'X', 'X', 'X'},
        {'I', 'X', 'C', 'X', 'I'},
        {'X', 'X', 'X', 'X', 'X'},
        {'X', 'I', 'X', 'I', 'X'}
    };
    Card card1 = new Card("Dragon", 3, 8, influence1);
    Card card2 = new Card("Dragon", 3, 8, influence2);
    assertEquals(card1, card2);
  }

  // equals method with different influence grids
  @Test
  public void testEqualsDifferentInfluenceGrids() {
    char[][] influence1 = {
        {'X', 'X', 'I', 'I', 'I'},
        {'X', 'I', 'X', 'X', 'X'},
        {'X', 'X', 'C', 'I', 'X'},
        {'X', 'I', 'X', 'X', 'X'},
        {'X', 'X', 'I', 'I', 'I'}
    };
    char[][] influence2 = {
        {'I', 'I', 'I', 'X', 'X'},
        {'X', 'X', 'X', 'I', 'X'},
        {'X', 'I', 'C', 'X', 'X'},
        {'X', 'X', 'X', 'I', 'X'},
        {'I', 'I', 'I', 'X', 'X'}
    };
    Card card1 = new Card("Warrior", 2, 4, influence1);
    Card card2 = new Card("Warrior", 2, 4, influence2);
    assertNotEquals(card1, card2);
  }

  // influence grid defensive copying
  @Test
  public void testInfluenceGridDefensiveCopying() {
    char[][] influence = {
        {'I', 'I', 'X', 'I', 'I'},
        {'I', 'X', 'X', 'X', 'I'},
        {'X', 'X', 'C', 'X', 'X'},
        {'I', 'X', 'X', 'X', 'I'},
        {'I', 'I', 'X', 'I', 'I'}
    };
    Card card = new Card("Golem", 3, 6, influence);
    influence[0][0] = 'X';
    assertEquals('I', card.getInfluence()[0][0]);
  }
}
