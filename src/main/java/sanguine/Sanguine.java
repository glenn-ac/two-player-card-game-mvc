package sanguine;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import sanguine.view.SanguineTextualView;

/**
 * Main class.
 */
public class Sanguine {

  /**
   * Reads deck from args[0], initializes 3x5 board, and auto-plays.
   *
   * @param args command line arguments, args[0] should be deck file path
   */
  public static void main(String[] args) {
    // Validate command line arguments
    if (args.length < 1) {
      System.out.println("Usage: java Sanguine <deck-file-path>");
      System.out.println("Example: java Sanguine docs/example.deck");
      return;
    }

    String deckPath = args[0];
    File deckFile = new File(deckPath);

    // Check if file exists
    if (!deckFile.exists()) {
      System.out.println("Error: File not found at path: " + deckPath);
      System.out.println("Please provide a valid deck configuration file.");
      return;
    }

    // Read deck from file
    List<Card> deck;
    try {
      deck = ReadsDeck.readDeck(deckFile);
    } catch (FileNotFoundException e) {
      System.out.println("Error: Could not read file: " + deckPath);
      return;
    } catch (IllegalArgumentException e) {
      System.out.println("Error: Invalid deck format: " + e.getMessage());
      return;
    }

    // Verify deck has enough cards
    if (deck.size() < 15) {
      System.out.println("Error: Deck must contain at least 15 cards for a 3x5 board.");
      System.out.println("Current deck has " + deck.size() + " cards.");
      return;
    }

    // Initialize game
    playGame(deck);
  }

  /**
   * Initialize and play a complete game.
   *
   * @param deck the deck of cards to use for both players
   */
  private static void playGame(List<Card> deck) {
    Player redPlayer = new Player(Player.Color.RED, deck, 5);
    Player bluePlayer = new Player(Player.Color.BLUE, deck, 5);

    SanguineGame game = new SanguineGame();
    game.startGame(3, 5, redPlayer, bluePlayer);

    SanguineTextualView view = new SanguineTextualView(game);

    // Print initial board state
    System.out.println("Initial Board:");
    printView(view);
    System.out.println();

    // play the game
    autoPlay(game, view);

    // Print final result
    printFinalResults(game, view);
  }

  /**
   * Automatically play the game until it ends.
   *
   * @param game the game model
   * @param view the textual view
   */
  private static void autoPlay(SanguineGame game, SanguineTextualView view) {
    while (!game.isGameOver()) {
      Player.Color currentPlayer = game.getCurrentPlayer();
      boolean moveMade = tryPlaceCard(game);

      if (moveMade) {
        System.out.println("Player " + currentPlayer + " placed a card:");
      } else {
        game.pass();
        System.out.println("Player " + currentPlayer + " passed:");
      }

      printView(view);
      System.out.println();
    }
  }

  /**
   * Try to place a card for the current player.
   * Checks all cards in hand against all valid cells.
   *
   * @param game the game model
   * @return true if a card was placed, false otherwise
   */
  private static boolean tryPlaceCard(SanguineGame game) {
    List<Card> hand = game.getCurrentHand();
    int rows = game.getRows();
    int cols = game.getCols();

    for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
      for (int row = 0; row < rows; row++) {
        for (int col = 0; col < cols; col++) {
          if (canPlaceCard(game, cardIndex, row, col)) {
            game.playCard(cardIndex, row, col);
            return true;
          }
        }
      }
    }
    return false;
  }

  /**
   * Check if a card can be placed at a given position.
   *
   * @param game      the game model
   * @param cardIndex index of card in hand
   * @param row       row position
   * @param col       column position
   * @return true if the card can be placed, false otherwise
   */
  private static boolean canPlaceCard(SanguineGame game, int cardIndex,
                                      int row, int col) {
    try {
      Player.Color currentPlayer = game.getCurrentPlayer();
      Player.Color cellOwner = game.getCellOwner(row, col);
      int pawnCount = game.getCellPawnCount(row, col);
      Card card = game.getCurrentHand().get(cardIndex);

      return cellOwner == currentPlayer
          && pawnCount >= card.getCost()
          && game.getCellCard(row, col) == null;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Print the textual view to console.
   *
   * @param view the textual view
   */
  private static void printView(SanguineTextualView view) {
    try {
      view.render();
    } catch (IOException e) {
      System.out.println("Error rendering view: " + e.getMessage());
    }
  }

  /**
   * Print final game results including winner.
   *
   * @param game the game model
   * @param view the textual view
   */
  private static void printFinalResults(SanguineGame game,
                                        SanguineTextualView view) {
    System.out.println("Game Over!");
    System.out.println("Final Board:");
    printView(view);
    System.out.println();

    Player.Color winner = game.getWinner();
    int redScore = game.getTotalScore(Player.Color.RED);
    int blueScore = game.getTotalScore(Player.Color.BLUE);

    System.out.println("Red Score: " + redScore);
    System.out.println("Blue Score: " + blueScore);

    if (winner == null) {
      System.out.println("Result: Tie!");
    } else {
      System.out.println("Winner: " + winner);
    }
  }
}


