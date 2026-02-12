package sanguine.strategy;

import java.util.List;
import sanguine.Card;
import sanguine.Player;
import sanguine.ReadOnlySanguineModel;


/**
 * Represents the strategy of choosing the first card and location that is
 * valid to play on and then play it.
 */
public class FillFirstStrategy implements Strategy {

  @Override
  public Move chooseMove(ReadOnlySanguineModel model, Player.Color player) {
    List<Card> currentHand = model.getCurrentHand();

    int rows = model.getRows();
    int cols = model.getCols();

    for (int cardIndex = 0; cardIndex < currentHand.size(); cardIndex++) {
      for (int rowIndex = 0; rowIndex < rows; rowIndex++) {
        for (int colIndex = 0; colIndex < cols; colIndex++) {
          if (model.isLegalMove(cardIndex, rowIndex, colIndex)) {
            //fixed: params were in wrong order
            return new Move(cardIndex, rowIndex, colIndex);
          }
        }
      }
    }
    return null;
  }

}
