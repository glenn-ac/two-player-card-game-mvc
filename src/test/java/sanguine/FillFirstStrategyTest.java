package sanguine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.List;
import org.junit.Test;
import sanguine.strategy.FillFirstStrategy;
import sanguine.strategy.MockSanguineModel;
import sanguine.strategy.Move;

/**
 * Testing the FillFirst strategy to make sure it takes the correct approach and
 * follows the rules set exactly.
 */
public class FillFirstStrategyTest {

  @Test //Tests to make sure it goes in order of rows
  public void choosesFirstOptionTest() {
    MockSanguineModel mock = new MockSanguineModel();

    mock.hand = List.of(new Card("X", 1, 1, new char[5][5]));
    mock.isLegal.put("0,0,1", false);
    mock.isLegal.put("0,0,0", false);
    mock.isLegal.put("0,0,2", false);
    mock.isLegal.put("0,0,3", true);

    FillFirstStrategy strategy = new FillFirstStrategy();
    Move move = strategy.chooseMove(mock, Player.Color.RED);

    assertEquals(new Move(0, 0, 3), move);

  }

  @Test //Tests to make sure it goes in order of rows
  public void choosesFirstOptionDifferentGameTest() {
    MockSanguineModel mock = new MockSanguineModel();
    //put moves out of order to ensure it actually checks in proper order.
    mock.hand = List.of(new Card("X", 1, 1, new char[5][5]));
    mock.isLegal.put("0,0,1", false);
    mock.isLegal.put("0,0,3", true);
    mock.isLegal.put("0,1,2", true);
    mock.isLegal.put("0,1,3", true);

    FillFirstStrategy strategy = new FillFirstStrategy();
    Move move = strategy.chooseMove(mock, Player.Color.RED);

    assertEquals(new Move(0, 0, 3), move);
  }

  @Test //Want to ensure it doesn't force a move if none are available.
  public void returnsNullForNoMoveTest() {
    MockSanguineModel mock = new MockSanguineModel();

    mock.hand = List.of(new Card("A", 1, 1, new char[5][5]));

    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 5; col++) {
        mock.isLegal.put("0," + row + "," + col, false);
      }
    }

    FillFirstStrategy strategy = new FillFirstStrategy();
    Move move = strategy.chooseMove(mock, Player.Color.RED);

    assertNull(move);
  }

  @Test // want to ensure that it starts with the first card then moves to next.
  public void startsWithCard0ThenMoveOnTest() {
    MockSanguineModel mock = new MockSanguineModel();

    mock.hand = List.of(
        new Card("A", 1, 1, new char[5][5]),
        new Card("B", 1, 1, new char[5][5])
    );

    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 5; col++) {
        mock.isLegal.put("0," + row + "," + col, false);
      }
    }
    mock.isLegal.put("1,0,0", true);

    FillFirstStrategy strategy = new FillFirstStrategy();
    Move move = strategy.chooseMove(mock, Player.Color.RED);

    assertEquals(new Move(1, 0, 0), move);

    assertEquals("isLegal(0,0,0)", mock.log.get(3));
    assertEquals("isLegal(1,0,0)", mock.log.get(mock.log.size() - 1));
  }

  @Test
  // Tests that FillFirst examines ALL possible cells on the grid when searching for a valid move.
  // Verifies by checking the mock's log to ensure every cell coordinate was queried.
  public void examinatesAllCellsOnGridTest() {
    MockSanguineModel mock = new MockSanguineModel();
    mock.rows = 3;
    mock.cols = 5;

    mock.hand = List.of(new Card("TestCard", 1, 1, new char[5][5]));

    // Set ALL moves as illegal so the strategy must check every single cell
    for (int row = 0; row < mock.rows; row++) {
      for (int col = 0; col < mock.cols; col++) {
        mock.isLegal.put("0," + row + "," + col, false);
      }
    }

    FillFirstStrategy strategy = new FillFirstStrategy();
    Move move = strategy.chooseMove(mock, Player.Color.RED);

    // Should return null since no legal moves exist
    assertNull(move);

    // Verify that ALL cells were examined by checking the log
    // The log should contain isLegal calls for every cell coordinate
    int expectedCellChecks = mock.rows * mock.cols;
    int actualCellChecks = 0;

    for (String logEntry : mock.log) {
      if (logEntry.startsWith("isLegal(0,")) {
        actualCellChecks++;
      }
    }

    assertEquals("FillFirst should examine all " + expectedCellChecks + " cells on the grid",
        expectedCellChecks, actualCellChecks);

    // Additionally verify the specific order: row 0 col 0, row 0 col 1, ..., row 2 col 4
    int logIndex = 3; // Skip getCurrentHand(), getRows(), getCols() calls
    for (int row = 0; row < mock.rows; row++) {
      for (int col = 0; col < mock.cols; col++) {
        String expectedLog = "isLegal(0," + row + "," + col + ")";
        assertEquals("Cell (" + row + "," + col + ") should be examined in order",
            expectedLog, mock.log.get(logIndex));
        logIndex++;
      }
    }
  }

}
