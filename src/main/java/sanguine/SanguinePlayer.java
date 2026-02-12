package sanguine;

import sanguine.view.Features;

/**
 * Represents a player in the Sanguine game.
 * Can be either a human player or a machine player using strategy
 */
public interface SanguinePlayer {

  /**
   * Register a listener to be notified of player actions.
   *
   * @param listener the listener to notify of player actions
   */
  void setPlayerActionsListener(Features listener);

  /**
   * Notify this player that it is their turn to play.
   * For human players, this does nothing
   * For machine players, this triggers the strategy
   */
  void yourTurn();

  /**
   * Get the color of this player.
   *
   * @return the player's color
   */
  Player.Color getColor();
}

