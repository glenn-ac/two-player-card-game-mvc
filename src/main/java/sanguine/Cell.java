package sanguine;

/**
 * A single cell on the game board.
 * If there's stuff in it, someone owns it
 */
public class Cell {
  private Player.Color owner;
  private int pawnCount;
  private Card card;

  /**
   * Makes an empty cell.
   */
  public Cell() {
    this.owner = null;
    this.pawnCount = 0;
    this.card = null;
  }

  /**
   * is cell totally empty.
   *
   * @return true if there's nothing here
   */
  public boolean isEmpty() {
    return pawnCount == 0 && card == null;
  }

  /**
   * Does this cell have pawns.
   *
   * @return true if there's at least one pawn here
   */
  public boolean hasPawns() {
    return pawnCount > 0;
  }

  /**
   * Does this cell have a card.
   *
   * @return true if there's a card here
   */
  public boolean hasCard() {
    return card != null;
  }

  /**
   * How many pawns are in this cell.
   *
   * @return the pawn count, 0-3
   */
  public int getPawnCount() {
    return pawnCount;
  }

  /**
   * Who owns this cell.
   *
   * @return the owner's color or null if noone owns it
   */
  public Player.Color getOwner() {
    return owner;
  }

  /**
   * What card is in this cell.
   *
   * @return the card, or null if there isn't one
   */
  public Card getCard() {
    return card;
  }

  /**
   * Put some pawns in this cell.
   *
   * @param owner who owns these pawns
   * @param count how many pawns, 1-3
   */
  public void setPawns(Player.Color owner, int count) {
    if (count < 0 || count > 3) {
      throw new IllegalArgumentException("Pawn count must be between 0 and 3");
    }
    this.owner = owner;
    this.pawnCount = count;
  }

  /**
   * Place a card in this cell. Kicks out any pawns that were here.
   *
   * @param owner who owns this card
   * @param card  the card to put here
   */
  public void setCard(Player.Color owner, Card card) {
    this.owner = owner;
    this.card = card;
    this.pawnCount = 0;
  }

  /**
   * Add a pawn to this cell, max of 3
   * Sets the owner if the cell was empty before.
   *
   * @param owner who owns this pawn
   */
  public void addPawn(Player.Color owner) {
    this.owner = owner;
    if (pawnCount < 3) {
      pawnCount++;
    }
  }

  /**
   * Change who owns the pawns in this cell.
   *
   * @param newOwner the new owner
   */
  public void convertOwnership(Player.Color newOwner) {
    this.owner = newOwner;
  }
}

