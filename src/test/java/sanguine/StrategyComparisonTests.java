package sanguine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.util.List;
import org.junit.Test;
import sanguine.strategy.FillFirstStrategy;
import sanguine.strategy.MaximizeRowScoreStrategy;
import sanguine.strategy.MockSanguineModel;
import sanguine.strategy.Move;

/**
 * Tests comparing different strategies to demonstrate they make different choices
 * in the same scenarios.
 */
public class StrategyComparisonTests {

  @Test
  public void strategiesMakeDifferentChoicesTest() {
    MockSanguineModel mock = new MockSanguineModel();

    mock.hand = List.of(new Card("A", 1, 5, new char[5][5]));

    // First legal position, won't win a row
    mock.isLegal.put("0,0,0", true);
    mock.rowScores.put("RED:0", 0);
    mock.rowScores.put("BLUE:0", 10);

    // Later position, WILL win a row
    mock.isLegal.put("0,2,1", true);
    mock.rowScores.put("RED:2", 3);
    mock.rowScores.put("BLUE:2", 5);

    FillFirstStrategy fillFirst = new FillFirstStrategy();
    MaximizeRowScoreStrategy maximize = new MaximizeRowScoreStrategy();

    Move fillFirstMove = fillFirst.chooseMove(mock, Player.Color.RED);
    Move maximizeMove = maximize.chooseMove(mock, Player.Color.RED);

    // FillFirst picks first legal spot
    assertEquals(new Move(0, 0, 0), fillFirstMove);
    // MaximizeRow picks spot that wins a row
    assertEquals(new Move(0, 2, 1), maximizeMove);
    // Verify different
    assertNotEquals(fillFirstMove, maximizeMove);
  }

  @Test //Shows MaximizeRow skips valid moves that don't win rows
  public void maximizeRowSkipsNonWinningMovesTest() {
    MockSanguineModel mock = new MockSanguineModel();

    mock.hand = List.of(
        new Card("A", 1, 1, new char[5][5]),
        new Card("B", 1, 5, new char[5][5])
    );

    // Card A at row 0 won't win
    mock.isLegal.put("0,0,1", true);
    mock.rowScores.put("RED:0", 0);
    mock.rowScores.put("BLUE:0", 10);

    // Card B at row 1 WILL win
    mock.isLegal.put("1,1,2", true);
    mock.rowScores.put("RED:1", 2);
    mock.rowScores.put("BLUE:1", 4);

    FillFirstStrategy fillFirst = new FillFirstStrategy();
    MaximizeRowScoreStrategy maximize = new MaximizeRowScoreStrategy();

    Move fillFirstMove = fillFirst.chooseMove(mock, Player.Color.RED);
    Move maximizeMove = maximize.chooseMove(mock, Player.Color.RED);

    // FillFirst picks first card, first legal spot
    assertEquals(new Move(0, 0, 1), fillFirstMove);
    // MaximizeRow skips card A and picks card B at row 1
    assertEquals(new Move(1, 1, 2), maximizeMove);
  }
}

