package sanguine.strategy;

import sanguine.Player;
import sanguine.ReadOnlySanguineModel;


/**
 * Represents a strategy of playing Sanguine.
 */
public interface Strategy {

  /**
   * Choose a move to play based on the strategy using the ReadOnly.
   *
   * @param model  model for the game.
   * @param player player who makes the move.
   * @return a move object.
   */
  Move chooseMove(ReadOnlySanguineModel model, Player.Color player);
}
