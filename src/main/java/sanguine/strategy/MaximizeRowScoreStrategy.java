package sanguine.strategy;

import java.util.List;
import sanguine.Card;
import sanguine.Player;
import sanguine.ReadOnlySanguineModel;


/**
 * Represents the strategy of choosing a card and location that will allow the current player to
 * win a particular row by making their row-score higher than the opponent's row-score.
 */
public class MaximizeRowScoreStrategy implements Strategy {

  @Override
  public Move chooseMove(ReadOnlySanguineModel model, Player.Color player) {
    List<Card> currentHand = model.getCurrentHand();

    int rows = model.getRows();
    int cols = model.getCols();

    Player.Color opponent =
        (player == Player.Color.BLUE) ? Player.Color.RED : Player.Color.BLUE;

    for (int row = 0; row < rows; row++) {
      int score = model.getRowScore(player, row);
      int opponentScore = model.getRowScore(opponent, row);

      if (opponentScore >= score) {
        for (int cardIndex = 0; cardIndex < currentHand.size(); cardIndex++) {
          Card card = currentHand.get(cardIndex);

          for (int col = 0; col < cols; col++) {
            if (model.isLegalMove(cardIndex, row, col)) {
              int updatedScore = score + card.getValue();

              if (updatedScore > opponentScore) {
                //fixed: params were in wrong order
                return new Move(cardIndex, row, col);
              }
            }
          }
        }
      }
    }

    return null;


  }

}
