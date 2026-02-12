package sanguine;


/**
 * Main interface for playing Sanguine.
 * Handles game state, makes sure you follow the rules, and lets you check what's going on.
 */
public interface SanguineModel extends ReadOnlySanguineModel {

  /**
   * Sets up the board and players.
   * Puts RED pawns in the first column and BLUE pawns in the last column.
   *
   * @param rows       how many rows (> 0)
   * @param cols       how many columns (> 1 and odd)
   * @param redPlayer  the red player
   * @param bluePlayer the blue player
   * @throws IllegalArgumentException if dimensions are invalid or players are null
   * @throws IllegalStateException    if you already started the game
   */
  void startGame(int rows, int cols, Player redPlayer, Player bluePlayer);

  /**
   * Play a card from your hand onto the board.
   * The card has to be legal to play there. After you play it,
   * the card's influence spreads, and then it's the other player's turn.
   *
   * @param cardIndex which card in your hand
   * @param row       which row to play it in
   * @param col       which column to play it in
   * @throws IllegalArgumentException if that's not a legal move
   * @throws IllegalStateException    if the game is over or hasn't started
   */
  void playCard(int cardIndex, int row, int col);

  /**
   * Pass your turn. Other player's turn now.
   *
   * @throws IllegalStateException if the game is over or hasn't started
   */
  void pass();

  /**
   * Register a listener to be notified of model status changes.
   *
   * @param listener the listener to add
   * @throws IllegalArgumentException if listener is null
   */
  void addModelStatusListener(ModelStatusListener listener);

}

