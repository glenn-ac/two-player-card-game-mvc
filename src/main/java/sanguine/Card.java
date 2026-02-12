package sanguine;

import java.util.Arrays;
import java.util.Objects;


/**
 * Card class creates each distinct card with its respective name, cost, value, and
 * the influence it has on the board. Store the impact of these cards for later use in
 * game implementation.
 */
public class Card {
  private final String name;
  private final int cost;
  private final int value;
  private final char[][] influence;


  /**
   * Creates the meaning and function of an individual card. Every card must have a name, cost,
   * value, and an influence that makes each card unique.
   *
   * @param name      name of the card
   * @param cost      how much the card costs
   * @param value     the value of the card
   * @param influence the impact it has on the board
   */
  public Card(String name, int cost, int value, char[][] influence) {
    if (name == null || name.isEmpty()) {
      throw new IllegalArgumentException("Card name cannot be null or empty");
    }
    if (cost < 0 || cost > 3) {
      throw new IllegalArgumentException("Card cost must be between 1 and 3");
    }
    if (value <= 0) {
      throw new IllegalArgumentException("Card value must be positive");
    }
    for (char[] row : influence) {
      if (row.length != 5) {
        throw new IllegalArgumentException("Card influence grid must be 5x5");
      }
    }
    char[][] copy = new char[5][5];
    for (int row = 0; row < 5; row++) {
      copy[row] = Arrays.copyOf(influence[row], 5);
    }

    this.name = name;
    this.cost = cost;
    this.value = value;
    this.influence = copy;
  }

  public String getName() {
    return name;
  }

  public int getCost() {
    return cost;
  }

  public int getValue() {
    return value;
  }

  public char[][] getInfluence() {
    return influence;
  }


  /**
   * Defines what makes 2 card the same. They are only equal if all 4 parameters
   * are the same.
   *
   * @param card card in the game Sanguine.
   * @return true if 2 cards are identical, false otherwise.
   */
  @Override
  public boolean equals(Object card) {
    if (this == card) {
      return true;
    }
    if (!(card instanceof Card card1)) {
      return false;
    }
    //fixed: equals method wasn't comparing the influence grid
    return cost == card1.cost && value == card1.value && name.equals(card1.name)
        && Arrays.deepEquals(influence, card1.influence);
  }


  /**
   * Stores each unique card in a different hash value to allow cards to be distinct based
   * on name, cost, and value.
   *
   * @return hash for the card.
   */
  @Override
  public int hashCode() {
    return Objects.hash(name, cost, value);
  }
}
