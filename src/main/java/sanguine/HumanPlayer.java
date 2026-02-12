package sanguine;

import sanguine.view.Features;

/**
 * Represents a human player in Sanguine.
 * Human players interact with the game through the GUI view,
 */
public class HumanPlayer implements SanguinePlayer {
  private final Player.Color color;
  private Features playerActionsListener;

  /**
   * Create a human player with the given color.
   *
   * @param color the player's color
   * @throws IllegalArgumentException if color is null
   */
  public HumanPlayer(Player.Color color) {
    if (color == null) {
      throw new IllegalArgumentException("Color cannot be null");
    }
    this.color = color;
  }

  @Override
  public void setPlayerActionsListener(Features listener) {
    this.playerActionsListener = listener;
  }

  @Override
  public void yourTurn() {
    // Human players do nothing here, wait for gui input
  }

  @Override
  public Player.Color getColor() {
    return color;
  }
}

