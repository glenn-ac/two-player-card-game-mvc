package sanguine;

import sanguine.strategy.Move;
import sanguine.strategy.Strategy;
import sanguine.view.Features;

/**
 * Represents a machine player in Sanguine.
 * Machine players use a strategy to automatically compute and execute moves.
 */
public class MachinePlayer implements SanguinePlayer {
  private final Player.Color color;
  private final Strategy strategy;
  private final ReadOnlySanguineModel model;
  private Features playerActionsListener;

  /**
   * Create a machine player with the given color and strategy.
   *
   * @param color    the player's color
   * @param strategy the strategy to use for choosing moves
   * @param model    the game model to observe when making decisions
   * @throws IllegalArgumentException if any parameter is null
   */
  public MachinePlayer(Player.Color color, Strategy strategy, ReadOnlySanguineModel model) {
    if (color == null) {
      throw new IllegalArgumentException("Color cannot be null");
    }
    if (strategy == null) {
      throw new IllegalArgumentException("Strategy cannot be null");
    }
    if (model == null) {
      throw new IllegalArgumentException("Model cannot be null");
    }
    this.color = color;
    this.strategy = strategy;
    this.model = model;
  }

  @Override
  public void setPlayerActionsListener(Features listener) {
    this.playerActionsListener = listener;
  }

  @Override
  public void yourTurn() {
    if (playerActionsListener == null) {
      return;
    }

    // Use strategy to compute the next move
    Move move = strategy.chooseMove(model, color);

    if (move == null) {
      // No valid moves available, pass turn
      playerActionsListener.passTurn();
    } else {
      // Execute the move by publishing player action events
      playerActionsListener.cardClicked(move.cardIndex());
      playerActionsListener.cellClicked(move.row(), move.col());
      playerActionsListener.confirmMove();
    }
  }

  @Override
  public Player.Color getColor() {
    return color;
  }
}
