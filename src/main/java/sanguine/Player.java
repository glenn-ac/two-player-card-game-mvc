package sanguine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Represent a single player in the game, they have their own hand,
 * color, and a deck of cards to play from. Sets the moves players can do
 * and allows users to see the details of the game.
 */

public class Player {
  private final Color color;
  private final List<Card> deck;
  private final List<Card> playersHand;
  private int nextDraw;


  /**
   * Creates a player with a color and deck.
   *
   * @param color            color the player has been assigned
   * @param deck             collection of cards to draw from
   * @param startingHandSize how many cards a player begins game with.
   */
  public Player(Color color, List<Card> deck, int startingHandSize) {
    if (deck == null || deck.isEmpty()) {
      throw new IllegalArgumentException("deck is null or empty");
    }
    //fixed: think u need to use just >. instructions say "not greater than a third of the deck"
    if (startingHandSize < 0 || startingHandSize > deck.size() / 3) {
      throw new IllegalArgumentException(
          "starting hand size must be less than or equal to 1/3 of deck size");
    }
    this.deck = new ArrayList<>(deck);
    this.playersHand = new ArrayList<>();
    this.color = color;
    this.nextDraw = 0;


    for (int card = 0; card < startingHandSize; card++) {
      drawCard();
    }
  }


  /**
   * Each time a player calls for a card to be drawn, as long the card is available
   * adds the card to the players hand.
   */
  public void drawCard() {
    if (nextDraw < deck.size()) {
      playersHand.add(deck.get(nextDraw));
      nextDraw++;
    }
  }

  public Color getColor() {
    return color;
  }


  /**
   * Checks for many cards are left in the deck.
   *
   * @return size of deck.
   */
  public int cardsLeftInDeck() {
    return deck.size();
  }

  /**
   * Checks the current hand as an unmodifiable list.
   *
   * @return players current hand.
   */
  public List<Card> currentHand() {
    return Collections.unmodifiableList(playersHand);
  }

  /**
   * After a card is played, removes the card from the hand.
   *
   * @param card card in players hand.
   */
  public void playsCard(Card card) {
    playersHand.remove(card);
  }


  /**
   * provides a readable understanding the games current state.
   *
   * @return players color, how many cards they have, and remaining cards in deck.
   */

  @Override
  public String toString() {
    return "Player: " + color + "Amount of Cards in hand: " + playersHand.size()
        + "Cards left in deck:" + cardsLeftInDeck();
  }


  //fixed: needs to be public so it's accessible for other classes
  // so they can reference player colors.

  /**
   * Enum class for the possible teams a player is on, RED and BLUE.
   */
  public enum Color { RED, BLUE }

}
