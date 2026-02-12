package sanguine.view;

import java.io.IOException;
import sanguine.Card;
import sanguine.Player;
import sanguine.SanguineModel;


/**
 * Textual view for the game Sanguine in string format.
 */
public class SanguineTextualView {
  private final SanguineModel model;
  private final Appendable out;


  /**
   * Constructor for model, ensures model exists before printing.
   *
   * @param model model for game of Sanguine.
   */
  public SanguineTextualView(SanguineModel model) {
    if (model == null) {
      throw new NullPointerException("model is null");
    }
    this.model = model;
    this.out = System.out;
  }


  @Override
  public String toString() {
    StringBuilder builder = new StringBuilder();
    int rows = model.getRows();
    int cols = model.getCols();

    for (int r = 0; r < rows; r++) {
      int redScore = model.getRowScore(Player.Color.RED, r);
      builder.append(String.format("%2d ", redScore));

      for (int c = 0; c < cols; c++) {
        Card card = model.getCellCard(r, c);
        int pawns = model.getCellPawnCount(r, c);
        Player.Color owner = model.getCellOwner(r, c);
        char cellSymbol;

        if (card != null) {
          cellSymbol = (owner == Player.Color.RED) ? 'R' : 'B';
        } else if (pawns > 0) {
          cellSymbol = (char) ('0' + pawns);
        } else {
          cellSymbol = '_';
        }
        builder.append(cellSymbol);
      }

      int blueScore = model.getRowScore(Player.Color.BLUE, r);
      builder.append(String.format(" %2d", blueScore));

      if (r < rows - 1) {
        builder.append("\n");
      }
    }

    return builder.toString();
  }

  /**
   * Outputs the string format for the game Sanguine.
   *
   * @throws IOException if appendable doesn't exist.
   */
  public void render() throws IOException {
    out.append(this.toString());
  }
}
