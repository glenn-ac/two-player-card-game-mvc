package sanguine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;
import sanguine.strategy.MaximizeRowScoreStrategy;
import sanguine.strategy.MockSanguineModel;
import sanguine.strategy.Move;

/**
 * Tests for MaximizeRowScore to ensure the strategy plays out the way the rules are set.
 */
public class MaximizeRowScoreStrategyTest {

  @Test //Ensures it finds a way to win, won't return null
  public void findWayToWinRowTest() {
    MockSanguineModel mock = new MockSanguineModel();

    mock.hand = List.of(new Card("A", 1, 2, new char[5][5]));

    mock.rowScores.put("RED:0", 0);
    mock.rowScores.put("BLUE:0", 1);

    mock.isLegal.put("0,0,2", true);

    MaximizeRowScoreStrategy strategy = new MaximizeRowScoreStrategy();
    Move move = strategy.chooseMove(mock, Player.Color.RED);

    assertEquals(new Move(0, 0, 2), move);
  }

  @Test
  public void findLosingRowWinTest() { //Ensures it finds the row where its losing, and takes
    //the win.
    MockSanguineModel mock = new MockSanguineModel();

    mock.hand = List.of(new Card("A", 1, 2, new char[5][5]));

    mock.rowScores.put("RED:0", 0);
    mock.rowScores.put("BLUE:0", 0);

    mock.rowScores.put("RED:1", 1);
    mock.rowScores.put("BLUE:1", 0);

    mock.rowScores.put("RED:2", 1);
    mock.rowScores.put("BLUE:2", 2);

    mock.isLegal.put("0,2,1", true);

    MaximizeRowScoreStrategy strategy = new MaximizeRowScoreStrategy();
    Move move = strategy.chooseMove(mock, Player.Color.RED);

    assertEquals(new Move(0, 2, 1), move);
  }

  @Test //Verifies strategy checks rows from top to bottom
  public void checksRowsFromTopToBottomTest() {
    MockSanguineModel mock = new MockSanguineModel();

    mock.hand = List.of(new Card("A", 1, 3, new char[5][5]));

    // Make row 0 already winning, row 1 losing, row 2 losing
    mock.rowScores.put("RED:0", 5);
    mock.rowScores.put("BLUE:0", 0);
    mock.rowScores.put("RED:1", 1);
    mock.rowScores.put("BLUE:1", 3);
    mock.rowScores.put("RED:2", 0);
    mock.rowScores.put("BLUE:2", 2);

    mock.isLegal.put("0,1,0", true);

    MaximizeRowScoreStrategy strategy = new MaximizeRowScoreStrategy();
    final Move move = strategy.chooseMove(mock, Player.Color.RED);

    // Verify it checked rows in order from top to bottom
    assertTrue(mock.log.contains("getRowScore(RED:0)"));
    assertTrue(mock.log.contains("getRowScore(BLUE:0)"));
    assertTrue(mock.log.contains("getRowScore(RED:1)"));
    assertTrue(mock.log.contains("getRowScore(BLUE:1)"));

    // Should choose row 1 since row 0 is already winning (1+3=4 > 3)
    assertEquals(new Move(0, 1, 0), move);
  }

  @Test //Ensures strategy returns null when no move can win any row
  public void returnsNullWhenNoWinningMoveTest() {
    MockSanguineModel mock = new MockSanguineModel();

    mock.hand = List.of(new Card("A", 1, 1, new char[5][5])); // Low value card

    // Red is losing all rows badly, card value too low to help
    mock.rowScores.put("RED:0", 0);
    mock.rowScores.put("BLUE:0", 10);
    mock.rowScores.put("RED:1", 0);
    mock.rowScores.put("BLUE:1", 10);
    mock.rowScores.put("RED:2", 0);
    mock.rowScores.put("BLUE:2", 10);

    // Some moves are legal but won't help win any row (1 + 0 < 10)
    mock.isLegal.put("0,0,1", true);
    mock.isLegal.put("0,1,1", true);
    mock.isLegal.put("0,2,1", true);

    MaximizeRowScoreStrategy strategy = new MaximizeRowScoreStrategy();
    Move move = strategy.chooseMove(mock, Player.Color.RED);

    assertNull(move); // Should return null since no move wins a row
  }

}
