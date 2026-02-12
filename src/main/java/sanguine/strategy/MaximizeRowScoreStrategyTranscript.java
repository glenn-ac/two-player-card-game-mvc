package sanguine.strategy;

import java.util.List;
import sanguine.Card;
import sanguine.Player;

/**
 * Class to get the full transcript for the MaximizeRowScore strategy using the mock,
 * that prints out each of the methods called and exactly what it is doing.
 */
public class MaximizeRowScoreStrategyTranscript {

  /**
   * Main method to run the transcript and show the order of operations
   * for MaximizeRowScoreStrategy.
   *
   * @param args command line arguments
   */
  public static void main(String[] args) {
    System.out.println("MaximizeRowScoreStrategy Transcript");
    System.out.println("This demonstrates that MaximizeRowScoreStrategy:");
    System.out.println("1. Visits rows from top to bottom");
    System.out.println("2. Only plays in rows where opponent is winning or tied");
    System.out.println("3. Chooses first card/position that gives a winning row-score\n");

    MockSanguineModel mock = new MockSanguineModel();
    mock.rows = 3;
    mock.cols = 5;

    // Create a hand with 2 cards
    mock.hand = List.of(
        new Card("CardA", 1, 2, new char[5][5]),
        new Card("CardB", 1, 3, new char[5][5])
    );

    // Set up row scores:
    // Row 0: RED is winning so skip this row
    mock.rowScores.put("RED:0", 3);
    mock.rowScores.put("BLUE:0", 1);

    // Row 1: BLUE is winning so RED should try to win this row
    mock.rowScores.put("RED:1", 1);
    mock.rowScores.put("BLUE:1", 2);

    // Row 2: Tied (2 = 2), so RED zshould try to win this row
    mock.rowScores.put("RED:2", 2);
    mock.rowScores.put("BLUE:2", 2);

    // Make card 0 at row 1, col 2 legal and winning
    mock.isLegal.put("0,1,2", true);

    MaximizeRowScoreStrategy strategy = new MaximizeRowScoreStrategy();
    System.out.println("Running MaximizeRowScoreStrategy...");
    System.out.println("Expected: Strategy should play in row 1 (where RED is losing)");
    System.out.println("and skip row 0 (where RED is already winning).\n");

    final Move move = strategy.chooseMove(mock, Player.Color.RED);

    System.out.println("\nTranscript of method calls");
    for (String logEntry : mock.log) {
      System.out.println(logEntry);
    }

    System.out.println("\nResult");
    if (move != null) {
      System.out.println("Chosen move: Card " + move.cardIndex()
          + " at position (" + move.row() + ", " + move.col() + ")");
    } else {
      System.out.println("No move chosen (strategy returned null)");
    }

    System.out.println("\nAnalysis ");
    System.out.println("The transcript shows MaximizeRowScoreStrategy:");
    System.out.println("1. Gets current hand and board dimensions");
    System.out.println("2. Checks row 0 scores: RED=3, BLUE=1 (RED winning, skip)");
    System.out.println("3. Checks row 1 scores: RED=1, BLUE=2 (RED losing, try to win)");
    System.out.println("4. Iterates through cards and positions for row 1");
    System.out.println("5. Finds a move that makes RED's score > BLUE's score");
    System.out.println("6. Stops immediately when winning move is found");
  }
}
