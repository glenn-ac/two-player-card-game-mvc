package sanguine;

/**
 * Listener interface for model status events in Sanguine.
 */
public interface ModelStatusListener {

  /**
   * Called when the active player changes.
   *
   * @param currentPlayer the color of the player whose turn it is
   */
  void turnChanged(Player.Color currentPlayer);

  /**
   * Called when the game ends.
   *
   * @param winner    the color of the winning player, null if draw
   * @param redScore  the final score for RED
   * @param blueScore the final score for BLUE
   */
  void gameOver(Player.Color winner, int redScore, int blueScore);
}

