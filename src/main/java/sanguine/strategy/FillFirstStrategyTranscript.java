package sanguine.strategy;

import java.util.List;
import sanguine.Card;
import sanguine.Player;

/**
 * Test to get the transcript to see exactly what the first strategy is
 * doing step by step in string format.
 */
public class FillFirstStrategyTranscript {

  /**
   * Main method to run the transcript and show the order of operations
   * for FillFirstStrategy.
   *
   * @param args command line arguments
   */
  public static void main(String[] args) {
    System.out.println("FillFirstStrategy Transcript");
    System.out.println("This demonstrates that FillFirstStrategy checks coordinates");
    System.out.println("in order: card 0 -> card 1 -> ..., row 0 -> row 1 -> ..., ");
    System.out.println("col 0 -> col 1 -> ...\n");

    MockSanguineModel mock = new MockSanguineModel();
    mock.rows = 3;
    mock.cols = 5;

    // Create a hand with 2 cards
    mock.hand = List.of(
        new Card("CardA", 1, 2, new char[5][5]),
        new Card("CardB", 1, 3, new char[5][5])
    );

    // Make only position (1, 3) legal for card 0
    // This forces the strategy to check all earlier positions first
    mock.isLegal.put("0,1,3", true);

    FillFirstStrategy strategy = new FillFirstStrategy();
    System.out.println("Running FillFirstStrategy...");
    System.out.println("Expected: Strategy should find legal move at card 0, row 1, col 3");
    System.out.println("But it must check all positions before that first.\n");

    final Move move = strategy.chooseMove(mock, Player.Color.RED);

    System.out.println("\nranscript of method calls");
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

    System.out.println("\nAnalysis");
    System.out.println("The transcript shows FillFirstStrategy:");
    System.out.println("1. Gets current hand and board dimensions");
    System.out.println("2. Iterates through cards in order (card 0 first)");
    System.out.println("3. For each card, iterates through rows top to bottom");
    System.out.println("4. For each row, iterates through columns left to right");
    System.out.println("5. Stops at the first legal move found");
  }
}
