package sanguine.view;


/**
 * GUI view interface for the Sanguine game.
 */
public interface SanguineView {

  /**
   * Makes the view visible after the view is made.
   */
  void makeVisible();

  /**
   * Update the view from the model.
   */
  void refresh();

  /**
   * Prints an error message if a command didn't process.
   *
   * @param error message shown when error occurs.
   */
  void showErrorMessage(String error);

  /**
   * Controllers features belong to the view.
   *
   * @param feats controller callback.
   */
  void setFeaturesListener(Features feats);

  /**
   * Card in players hand is highlighted.
   *
   * @param index card index in hand.
   */
  void highlightCard(int index);

  /**
   * Cell on board is highlighted.
   *
   * @param row row of cell to be highlighted.
   * @param col column of cell to be highlighted.
   */
  void highlightCell(int row, int col);

  /**
   * Set the title of the view window.
   *
   * @param title the title to display
   */
  void setTitle(String title);
}
