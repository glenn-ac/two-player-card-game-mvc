package sanguine;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import sanguine.view.SanguineGraphicsView;

/**
 * Sanguine game implementation.
 * Handles the board, makes sure you play by the rules, keeps track of everything,
 * and figures out scores.
 */
public class SanguineGame implements SanguineModel {
  private final List<ModelStatusListener> statusListeners;
  private Cell[][] board;
  private int rows;
  private int cols;
  private Player redPlayer;
  private Player bluePlayer;
  private Player.Color currentPlayer;
  private boolean gameStarted;
  private boolean lastPlayerPassed;
  private boolean gameOver;

  // INVARIANT: rows > 0
  // INVARIANT: cols > 1 and cols is odd
  // INVARIANT: currentPlayer is either RED or BLUE when game is started
  // INVARIANT: board dimensions match rows and cols when game is started

  /**
   * Makes a new Sanguine game.
   * You got to call startGame() before you can actually play though.
   */
  public SanguineGame() {
    this.gameStarted = false;
    this.gameOver = false;
    this.lastPlayerPassed = false;
    this.statusListeners = new ArrayList<>();
  }

  /**
   * Main method to run the Sanguine game with command-line configuration.
   *
   * <p>Usage: java -jar sanguine-dev.jar rows cols redDeckPath blueDeckPath
   * redPlayerType bluePlayerType
   *
   * <p>Player types: "human", "strategy1" (FillFirst), "strategy2" (MaximizeRowScore)
   *
   * <p>Example: java -jar sanguine-dev.jar 5 11 docs/red.config docs/blue.config
   * human strategy1
   *
   * @param args command line arguments
   */
  public static void main(String[] args) {
    // Check for correct number of arguments
    if (args.length != 6) {
      System.err.println("Usage: java -jar sanguine-dev.jar rows cols "
          + "redDeckPath blueDeckPath redPlayerType bluePlayerType");
      System.err.println("Player types: human, strategy1, strategy2");
      System.err.println("Example: java -jar sanguine-dev.jar 5 11 docs/deck.config "
          + "docs/deck.config human strategy1");
      return;
    }

    try {
      // Parse command-line arguments
      final int rows = Integer.parseInt(args[0]);
      final int cols = Integer.parseInt(args[1]);
      String redDeckPath = args[2];
      String blueDeckPath = args[3];
      String redPlayerType = args[4].toLowerCase();
      String bluePlayerType = args[5].toLowerCase();

      // Load decks
      List<Card> redDeck = ReadsDeck.readDeck(new File(redDeckPath));
      List<Card> blueDeck = ReadsDeck.readDeck(new File(blueDeckPath));

      // Create Player objects (deck holders)
      final Player redPlayerDeck = new Player(Player.Color.RED, redDeck, 5);
      final Player bluePlayerDeck = new Player(Player.Color.BLUE, blueDeck, 5);

      // Create the model
      SanguineGame model = new SanguineGame();

      // Create views for each player
      SanguineGraphicsView viewRed = new SanguineGraphicsView(model);
      SanguineGraphicsView viewBlue = new SanguineGraphicsView(model);

      // Create SanguinePlayer objects (human or machine)
      SanguinePlayer redPlayer = createPlayer(redPlayerType, Player.Color.RED, model);
      SanguinePlayer bluePlayer = createPlayer(bluePlayerType, Player.Color.BLUE, model);

      // Create controllers
      SanguineController controllerRed = new SanguineController(model, redPlayer,
          viewRed, Player.Color.RED);
      SanguineController controllerBlue = new SanguineController(model, bluePlayer,
          viewBlue, Player.Color.BLUE);

      // Start the game
      model.startGame(rows, cols, redPlayerDeck, bluePlayerDeck);

      // Make views visible and position them
      viewRed.makeVisible();
      viewBlue.makeVisible();

      // Position windows so they don't overlap
      positionWindows(viewRed, viewBlue);

    } catch (NumberFormatException e) {
      System.err.println("Error: rows and cols must be valid integers");
      System.err.println(e.getMessage());
    } catch (FileNotFoundException e) {
      System.err.println("Error: Could not find deck configuration file");
      System.err.println(e.getMessage());
    } catch (IllegalArgumentException e) {
      System.err.println("Error: " + e.getMessage());
    } catch (Exception e) {
      System.err.println("Unexpected error: " + e.getMessage());
      e.printStackTrace();
    }

  }

  /**
   * Create a SanguinePlayer based on the player type string.
   *
   * @param playerType "human", "strategy1", or "strategy2"
   * @param color      the player's color
   * @param model      the game model
   * @return the created player
   * @throws IllegalArgumentException if playerType is invalid
   */
  private static SanguinePlayer createPlayer(String playerType, Player.Color color,
                                             ReadOnlySanguineModel model) {
    switch (playerType) {
      case "human":
        return new HumanPlayer(color);
      case "strategy1":
        return new MachinePlayer(color, new sanguine.strategy.FillFirstStrategy(), model);
      case "strategy2":
        return new MachinePlayer(color, new sanguine.strategy.MaximizeRowScoreStrategy(), model);
      default:
        throw new IllegalArgumentException("Invalid player type: " + playerType
            + ". Must be 'human', 'strategy1', or 'strategy2'");
    }
  }

  /**
   * Position two windows so they don't overlap.
   * Places them side by side on the screen.
   *
   * @param view1 first view
   * @param view2 second view
   */
  private static void positionWindows(SanguineGraphicsView view1,
                                      SanguineGraphicsView view2) {
    // Get frames from views using reflection or assume they're accessible
    // For now, set location with some offset
    javax.swing.SwingUtilities.invokeLater(() -> {
      if (view1.getTopLevelAncestor() instanceof javax.swing.JFrame frame1
          && view2.getTopLevelAncestor() instanceof javax.swing.JFrame frame2) {

        // Position first window on left side
        frame1.setLocation(50, 50);

        // Position second window to the right of first
        int horizontalOffset = frame1.getWidth() + 60;
        frame2.setLocation(50 + horizontalOffset, 50);
      }
    });
  }

  @Override
  public void startGame(int rows, int cols, Player redPlayer, Player bluePlayer) {
    if (gameStarted) {
      throw new IllegalStateException("Game has already been started");
    }
    if (rows <= 0) {
      throw new IllegalArgumentException("Rows must be greater than 0");
    }
    if (cols <= 1 || cols % 2 == 0) {
      throw new IllegalArgumentException("Columns must be greater than 1 and odd");
    }
    if (redPlayer == null || bluePlayer == null) {
      throw new IllegalArgumentException("Players cannot be null");
    }

    this.rows = rows;
    this.cols = cols;
    this.redPlayer = redPlayer;
    this.bluePlayer = bluePlayer;
    this.currentPlayer = Player.Color.RED;
    this.board = new Cell[rows][cols];
    this.gameStarted = true;

    initializeBoard();

    // Notify listeners that the game has started and it's RED's turn
    notifyTurnChanged();
  }

  /**
   * Sets up the board with empty cells and starting pawns.
   * First column gets RED pawns, last column gets BLUE pawns.
   */
  private void initializeBoard() {
    for (int row = 0; row < rows; row++) {
      for (int col = 0; col < cols; col++) {
        board[row][col] = new Cell();
        if (col == 0) {
          board[row][col].setPawns(Player.Color.RED, 1);
        } else if (col == cols - 1) {
          board[row][col].setPawns(Player.Color.BLUE, 1);
        }
      }
    }
  }

  @Override
  public void playCard(int cardIndex, int row, int col) {
    checkGameState();
    validatePlayCard(cardIndex, row, col);

    Card card = getCurrentPlayerObject().currentHand().get(cardIndex);
    board[row][col].setCard(currentPlayer, card);
    getCurrentPlayerObject().playsCard(card);

    applyInfluence(card, row, col);

    lastPlayerPassed = false;
    switchPlayer();
    drawCardForCurrentPlayer();
  }

  /**
   * Checks if you can actually play that card there.
   */
  private void validatePlayCard(int cardIndex, int row, int col) {
    if (row < 0 || row >= rows || col < 0 || col >= cols) {
      throw new IllegalArgumentException("Invalid board position");
    }
    List<Card> hand = getCurrentPlayerObject().currentHand();
    if (cardIndex < 0 || cardIndex >= hand.size()) {
      throw new IllegalArgumentException("Invalid card index");
    }
    Cell cell = board[row][col];
    if (!cell.hasPawns()) {
      throw new IllegalArgumentException("Cell must have pawns to place a card");
    }
    if (cell.getOwner() != currentPlayer) {
      throw new IllegalArgumentException("Cell must be owned by current player");
    }
    Card card = hand.get(cardIndex);
    if (cell.getPawnCount() < card.getCost()) {
      throw new IllegalArgumentException("Not enough pawns to cover card cost");
    }
  }

  /**
   * Spreads the card's influence to nearby cells.
   */
  private void applyInfluence(Card card, int cardRow, int cardCol) {
    char[][] influence = card.getInfluence();
    boolean isBlue = (currentPlayer == Player.Color.BLUE);

    for (int influenceRow = 0; influenceRow < 5; influenceRow++) {
      for (int influenceCol = 0; influenceCol < 5; influenceCol++) {
        if (influence[influenceRow][influenceCol] == 'I') {
          int actualCol = isBlue ? (4 - influenceCol) : influenceCol;
          int boardRow = cardRow + (influenceRow - 2);
          int boardCol = cardCol + (actualCol - 2);

          if (isValidPosition(boardRow, boardCol)) {
            applyInfluenceToCell(boardRow, boardCol);
          }
        }
      }
    }
  }

  /**
   * Apply influence to one cell, depending on what's already there.
   */
  private void applyInfluenceToCell(int row, int col) {
    Cell cell = board[row][col];

    if (cell.hasCard()) {
      return;
    }

    if (cell.isEmpty()) {
      cell.addPawn(currentPlayer);
    } else if (cell.hasPawns()) {
      if (cell.getOwner() == currentPlayer) {
        cell.addPawn(currentPlayer);
      } else {
        cell.convertOwnership(currentPlayer);
      }
    }
  }

  /**
   * Is this position on the board.
   */
  private boolean isValidPosition(int row, int col) {
    return row >= 0 && row < rows && col >= 0 && col < cols;
  }

  @Override
  public void pass() {
    checkGameState();
    if (lastPlayerPassed) {
      gameOver = true;
      // Notify listeners that the game has ended
      notifyGameOver();
    } else {
      lastPlayerPassed = true;
      switchPlayer();
      drawCardForCurrentPlayer();
    }
  }

  /**
   * Switch to the other player and notify listeners of the turn change.
   */
  private void switchPlayer() {
    currentPlayer = (currentPlayer == Player.Color.RED)
        ? Player.Color.BLUE : Player.Color.RED;
    notifyTurnChanged();
  }

  /**
   * Draw a card for the current player if they have any left.
   */
  private void drawCardForCurrentPlayer() {
    getCurrentPlayerObject().drawCard();
  }

  /**
   * Get the actual Player object for whoever turn it is.
   */
  private Player getCurrentPlayerObject() {
    return (currentPlayer == Player.Color.RED) ? redPlayer : bluePlayer;
  }

  /**
   * Make sure the game is actually ready for someone to make a move.
   */
  private void checkGameState() {
    if (!gameStarted) {
      throw new IllegalStateException("Game has not been started");
    }
    if (gameOver) {
      throw new IllegalStateException("Game is over");
    }
  }

  @Override
  public boolean isGameOver() {
    return gameOver;
  }

  @Override
  public Player.Color getCurrentPlayer() {
    if (!gameStarted) {
      throw new IllegalStateException("Game has not been started");
    }
    return currentPlayer;
  }

  @Override
  public Player.Color getWinner() {
    if (!gameOver) {
      return null;
    }

    int redScore = getTotalScore(Player.Color.RED);
    int blueScore = getTotalScore(Player.Color.BLUE);

    if (redScore > blueScore) {
      return Player.Color.RED;
    } else if (blueScore > redScore) {
      return Player.Color.BLUE;
    } else {
      return null;
    }
  }

  @Override
  public Player.Color getCellOwner(int row, int col) {
    validateCoordinates(row, col);
    return board[row][col].getOwner();
  }

  @Override
  public int getCellPawnCount(int row, int col) {
    validateCoordinates(row, col);
    return board[row][col].getPawnCount();
  }

  @Override
  public Card getCellCard(int row, int col) {
    validateCoordinates(row, col);
    return board[row][col].getCard();
  }

  /**
   * Make sure these coordinates are actually on the board.
   */
  private void validateCoordinates(int row, int col) {
    if (row < 0 || row >= rows || col < 0 || col >= cols) {
      throw new IllegalArgumentException("Coordinates out of bounds");
    }
  }

  @Override
  public int getRowScore(Player.Color color, int row) {
    if (row < 0 || row >= rows) {
      throw new IllegalArgumentException("Row index out of bounds");
    }

    int score = 0;
    for (int col = 0; col < cols; col++) {
      Cell cell = board[row][col];
      if (cell.hasCard() && cell.getOwner() == color) {
        score += cell.getCard().getValue();
      }
    }
    return score;
  }

  @Override
  public int getTotalScore(Player.Color color) {
    int totalScore = 0;

    for (int row = 0; row < rows; row++) {
      int redRowScore = getRowScore(Player.Color.RED, row);
      int blueRowScore = getRowScore(Player.Color.BLUE, row);

      if (color == Player.Color.RED && redRowScore > blueRowScore) {
        totalScore += redRowScore;
      } else if (color == Player.Color.BLUE && blueRowScore > redRowScore) {
        totalScore += blueRowScore;
      }
    }

    return totalScore;
  }

  @Override
  public List<Card> getCurrentHand() {
    if (!gameStarted) {
      throw new IllegalStateException("Game has not been started");
    }
    return getCurrentPlayerObject().currentHand();
  }

  @Override
  public int getRows() {
    return rows;
  }

  @Override
  public int getCols() {
    return cols;
  }

  @Override
  public boolean isLegalMove(int cardIndex, int row, int col) {
    try {
      checkGameState();
      validatePlayCard(cardIndex, row, col);
      return true;
    } catch (IllegalStateException | IllegalArgumentException e) {
      return false;
    }
  }

  //Note, This is for getting a copy of a non-mutable board that the user.
  @Override
  public Cell[][] copyBoard() {
    Cell[][] copy = new Cell[rows][cols];
    for (int row = 0; row < rows; row++) {
      for (int col = 0; col < cols; col++) {
        Cell nonCopy = board[row][col];
        Cell newCopy = new Cell();

        if (nonCopy.hasPawns()) {
          newCopy.setPawns(nonCopy.getOwner(), nonCopy.getPawnCount());
        }
        if (nonCopy.hasCard()) {
          newCopy.setCard(nonCopy.getOwner(), nonCopy.getCard());
        }
        copy[row][col] = newCopy;

      }
    }
    return copy;
  }

  @Override
  public void addModelStatusListener(ModelStatusListener listener) {
    if (listener == null) {
      throw new IllegalArgumentException("Listener cannot be null");
    }
    statusListeners.add(listener);
  }

  /**
   * Notify all registered listeners that the turn has changed.
   */
  private void notifyTurnChanged() {
    for (ModelStatusListener listener : statusListeners) {
      listener.turnChanged(currentPlayer);
    }
  }

  /**
   * Notify all registered listeners that the game has ended.
   */
  private void notifyGameOver() {
    Player.Color winner = getWinner();
    int redScore = getTotalScore(Player.Color.RED);
    int blueScore = getTotalScore(Player.Color.BLUE);

    for (ModelStatusListener listener : statusListeners) {
      listener.gameOver(winner, redScore, blueScore);
    }
  }

}

