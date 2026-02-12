package sanguine.view;


/**
 * Features of the board view the player can interact with.
 */
public interface Features {

  /**
   * When a player clicks on a card in their hand.
   *
   * @param index index of card in hand.
   */
  void cardClicked(int index);

  /**
   * When a player clicks on a cell on the board.
   *
   * @param row row of the cell user clicked.
   * @param col column of the cell user clicked.
   */
  void cellClicked(int row, int col);


  /**
   * Player can confirm a move by handling a keyboard input.
   */
  void confirmMove();

  /**
   * Player can pass their turn by handling a keyboard input.
   */
  void passTurn();

}
