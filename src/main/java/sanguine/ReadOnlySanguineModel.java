package sanguine;

import java.util.List;


/**
 * Interface for all non-mutable methods of SanguineGame. Essentially a
 * viewable version of Sanguine that doesn't include actual moves, but simply
 * observations.
 */
public interface ReadOnlySanguineModel {

  /**
   * Game over?
   * Game ends when both players pass back-to-back.
   *
   * @return true if game's done
   */
  boolean isGameOver();

  /**
   * Who's turn.
   *
   * @return the current player's color
   * @throws IllegalStateException if the game hasn't started yet
   */
  Player.Color getCurrentPlayer();

  /**
   * Who won?
   * Winner is whoever has the higher total score.
   *
   * @return the winner's color, or null if it's a tie or game isn't over yet
   */
  Player.Color getWinner();

  /**
   * Who owns this cell.
   *
   * @param row which row
   * @param col which column
   * @return the owner's color, or null if nobody owns it
   * @throws IllegalArgumentException if asking about a cell that doesn't exist
   */
  Player.Color getCellOwner(int row, int col);

  /**
   * How many pawns are in this cell.
   *
   * @param row which row
   * @param col which column
   * @return the pawn count (0-3)
   * @throws IllegalArgumentException if asking about a cell that doesn't exist
   */
  int getCellPawnCount(int row, int col);

  /**
   * What card is in this cell.
   *
   * @param row which row
   * @param col which column
   * @return the card, or null if there isn't one
   * @throws IllegalArgumentException if asking about a cell that doesn't exist
   */
  Card getCellCard(int row, int col);

  /**
   * Player's score in this row?
   * Just adds up all their card values in that row.
   *
   * @param color which player
   * @param row   which row
   * @return that player's row score
   * @throws IllegalArgumentException if that row doesn't exist
   */
  int getRowScore(Player.Color color, int row);

  /**
   * Player's total score across all rows?
   * You only get points for rows where you beat the other player.
   *
   * @param color which player
   * @return their total score
   */
  int getTotalScore(Player.Color color);

  /**
   * What cards does the current player have.
   *
   * @return a list of cards in their hand (you can't modify it though)
   * @throws IllegalStateException if the game hasn't started yet
   */
  List<Card> getCurrentHand();

  /**
   * How many rows does the board have.
   *
   * @return the number of rows
   */
  int getRows();

  /**
   * How many columns does the board have.
   *
   * @return the number of columns
   */
  int getCols();


  /**
   * Is the move the player made legal or not, non-mutable.
   *
   * @param cardIndex index of card in players hand.
   * @param row       row the card is placed.
   * @param col       column the card is placed
   * @return is the move legal or not
   */
  boolean isLegalMove(int cardIndex, int row, int col);


  /**
   * Copy's the boards state, user can see the board but not mutate it.
   *
   * @return copy of the board.
   */
  Cell[][] copyBoard();
}

