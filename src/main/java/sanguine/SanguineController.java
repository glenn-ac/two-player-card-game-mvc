package sanguine;

import javax.swing.JOptionPane;
import sanguine.view.Features;
import sanguine.view.SanguineView;

/**
 * Controller for the Sanguine game.
 * Mediates between the model, view, and player on behalf of a single player.
 * Enforces turn-based play and handles player actions.
 */
public class SanguineController implements Features, ModelStatusListener {
  private final SanguineModel model;
  private final SanguinePlayer player;
  private final SanguineView view;
  private final Player.Color playerColor;

  private Integer selectedCardIndex;
  private Integer selectedCellRow;
  private Integer selectedCellCol;
  private boolean isMyTurn;

  /**
   * Create a controller for a specific player.
   *
   * @param model       the game model
   * @param player      the player this controller represents
   * @param view        the view for this player
   * @param playerColor the color of the player this controller represents
   * @throws IllegalArgumentException if any parameter is null
   */
  public SanguineController(SanguineModel model, SanguinePlayer player,
                            SanguineView view, Player.Color playerColor) {
    if (model == null) {
      throw new IllegalArgumentException("Model cannot be null");
    }
    if (player == null) {
      throw new IllegalArgumentException("Player cannot be null");
    }
    if (view == null) {
      throw new IllegalArgumentException("View cannot be null");
    }
    if (playerColor == null) {
      throw new IllegalArgumentException("Player color cannot be null");
    }

    this.model = model;
    this.player = player;
    this.view = view;
    this.playerColor = playerColor;
    this.isMyTurn = false;

    // Register this controller as a listener for view events
    view.setFeaturesListener(this);

    // Register this controller as a listener for player events
    player.setPlayerActionsListener(this);

    // Register this controller as a listener for model events
    model.addModelStatusListener(this);
  }

  @Override
  public void cardClicked(int index) {
    if (!isMyTurn) {
      return; // Not this player's turn, ignore
    }

    // Store the selected card
    selectedCardIndex = index;
    view.highlightCard(index);
  }

  @Override
  public void cellClicked(int row, int col) {
    if (!isMyTurn) {
      return; // Not this player's turn, ignore
    }

    // Store the selected cell
    selectedCellRow = row;
    selectedCellCol = col;
    view.highlightCell(row, col);
  }

  @Override
  public void confirmMove() {
    if (!isMyTurn) {
      return; // Not this player's turn, ignore
    }

    // Check if both card and cell have been selected
    if (selectedCardIndex == null) {
      view.showErrorMessage("Please select a card from your hand first");
      return;
    }

    if (selectedCellRow == null || selectedCellCol == null) {
      view.showErrorMessage("Please select a cell on the board first");
      return;
    }

    // Attempt to play the card
    try {
      model.playCard(selectedCardIndex, selectedCellRow, selectedCellCol);

      // Clear selections after successful move
      clearSelections();
      view.refresh();
    } catch (IllegalArgumentException | IllegalStateException e) {
      // Show error message to user
      view.showErrorMessage(e.getMessage());
    }
  }

  @Override
  public void passTurn() {
    if (!isMyTurn) {
      return; // Not this player's turn, ignore
    }

    // Clear any selections before passing
    clearSelections();

    try {
      model.pass();
      view.refresh();
    } catch (IllegalStateException e) {
      view.showErrorMessage(e.getMessage());
    }
  }

  @Override
  public void turnChanged(Player.Color currentPlayer) {
    // Check if it's now this player's turn
    final boolean wasMyTurn = isMyTurn;
    isMyTurn = (currentPlayer == playerColor);

    // Update view title to show turn status
    String title = "Sanguine - " + playerColor;
    if (isMyTurn) {
      title += " (Your Turn)";
    } else {
      title += " (Waiting...)";
    }
    view.setTitle(title);

    // Refresh the view to show current state
    view.refresh();

    // If it just became this player's turn, notify the player
    if (isMyTurn && !wasMyTurn) {
      player.yourTurn();
    }
  }

  @Override
  public void gameOver(Player.Color winner, int redScore, int blueScore) {
    // Display game over message
    String message;
    if (winner == null) {
      message = String.format("Game Over - It's a Tie!\nRED: %d | BLUE: %d",
          redScore, blueScore);
    } else if (winner == playerColor) {
      message = String.format("You Win!\nRED: %d | BLUE: %d",
          redScore, blueScore);
    } else {
      message = String.format("You Lose!\nRED: %d | BLUE: %d",
          redScore, blueScore);
    }

    JOptionPane.showMessageDialog(null, message, "Game Over",
        JOptionPane.INFORMATION_MESSAGE);

    view.refresh();
  }

  /**
   * Clear all current selections.
   */
  private void clearSelections() {
    selectedCardIndex = null;
    selectedCellRow = null;
    selectedCellCol = null;
    view.highlightCard(-1);
    view.highlightCell(-1, -1);
  }
}

