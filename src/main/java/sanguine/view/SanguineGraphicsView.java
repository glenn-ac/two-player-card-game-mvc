package sanguine.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import sanguine.Card;
import sanguine.Cell;
import sanguine.Player;
import sanguine.ReadOnlySanguineModel;


/**
 * Implementation of the SanguineView interface, which uses Java Swing to show the user
 * the view of the board in Sanguine. Highlights user clicks, prints error messages
 * when errors occur, and consistently prints the new board after each move. Player can see
 * their hand, the card or cell the clicked in a highlighted format, and play the game with a
 * legitimate view.
 */
public class SanguineGraphicsView extends JPanel implements SanguineView {
  // Default sizes (used for preferred size calculation)
  private static final int DEFAULT_CELL_SIZE = 80;
  private static final int DEFAULT_CARD_WIDTH = 90;
  private static final int DEFAULT_CARD_HEIGHT = 120;
  private static final int MARGIN = 20;
  private static final int SCORE_LABEL_WIDTH = 60;
  private static final Color HIGHLIGHT_COLOR = Color.CYAN;
  private static final Color RED_COLOR = new Color(220, 50, 50);
  private static final Color BLUE_COLOR = new Color(50, 50, 220);
  private final ReadOnlySanguineModel model;
  private JFrame frame;
  private Features featuresListener;
  private int highlightedCardIndex = -1;
  private int highlightedCellRow = -1;
  private int highlightedCellCol = -1;

  // Dynamic sizes calculated based on window size
  private int cellSize = DEFAULT_CELL_SIZE;
  private int cardWidth = DEFAULT_CARD_WIDTH;
  private int cardHeight = DEFAULT_CARD_HEIGHT;

  /**
   * Constructor for SanguineGraphicsView.
   *
   * @param model for read only model to display
   */
  public SanguineGraphicsView(ReadOnlySanguineModel model) {
    if (model == null) {
      throw new IllegalArgumentException("Model can't be null");
    }
    this.model = model;
    this.setBackground(Color.WHITE);
    this.setFocusable(true);
    setupListeners();
    setupResizeListener();
  }

  /**
   * Set up resize listener to recalculate dynamic sizes when window is resized.
   */
  private void setupResizeListener() {
    addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        recalculateSizes();
        repaint();
      }
    });
  }

  /**
   * Recalculate cell and card sizes based on current panel dimensions.
   */
  private void recalculateSizes() {
    int panelWidth = getWidth();
    int panelHeight = getHeight();

    if (panelWidth <= 0 || panelHeight <= 0) {
      return;
    }

    int rows = model.getRows();
    int cols = model.getCols();
    int handSize = model.getCurrentHand().size();

    // Calculate available space for the board (accounting for margins and score labels)
    int availableBoardWidth = panelWidth - (2 * MARGIN) - (2 * SCORE_LABEL_WIDTH);
    int availableBoardHeight = panelHeight - (3 * MARGIN) - DEFAULT_CARD_HEIGHT;

    // Calculate cell size based on available space
    int cellByWidth = availableBoardWidth / cols;
    int cellByHeight = availableBoardHeight / rows;
    cellSize = Math.max(40, Math.min(cellByWidth, cellByHeight));

    // Calculate card size based on available width and hand size
    int availableCardWidth = panelWidth - (2 * MARGIN);
    if (handSize > 0) {
      int cardByWidth = (availableCardWidth - (handSize - 1) * 10) / handSize;
      cardWidth = Math.max(60, Math.min(cardByWidth, DEFAULT_CARD_WIDTH + 30));
    }

    // Card height proportional to card width
    cardHeight = (int) (cardWidth * 1.33);
  }

  /**
   * Set up mouse and keyboard listeners.
   */
  private void setupListeners() {
    addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        handleMouseClick(e.getX(), e.getY());
      }
    });

    addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent e) {
        handleKeyPress(e);
      }
    });
  }

  /**
   * Handle mouse clicks on cards or cells.
   */
  private void handleMouseClick(int x, int y) {
    int cardIndex = getCardIndexAt(x, y);
    if (cardIndex != -1) {
      if (highlightedCardIndex == cardIndex) {
        highlightedCardIndex = -1;
      } else {
        highlightedCardIndex = cardIndex;
        highlightedCellRow = -1;
        highlightedCellCol = -1;
      }
      if (featuresListener != null) {
        featuresListener.cardClicked(cardIndex);
      }
      repaint();
      return;
    }

    int[] cellCoords = getCellAt(x, y);
    if (cellCoords != null) {
      int row = cellCoords[0];
      int col = cellCoords[1];
      if (highlightedCellRow == row && highlightedCellCol == col) {
        highlightedCellRow = -1;
        highlightedCellCol = -1;
      } else {
        highlightedCellRow = row;
        highlightedCellCol = col;
      }
      if (featuresListener != null) {
        featuresListener.cellClicked(row, col);
      }
      repaint();
    }
  }

  /**
   * Handle keyboard input.
   */
  private void handleKeyPress(KeyEvent e) {
    if (featuresListener != null) {
      if (e.getKeyCode() == KeyEvent.VK_ENTER) {
        featuresListener.confirmMove();
      } else if (e.getKeyCode() == KeyEvent.VK_P) {
        featuresListener.passTurn();
      }
    }
  }

  /**
   * Get card index at given coordinates.
   */
  private int getCardIndexAt(int x, int y) {
    List<Card> hand = model.getCurrentHand();
    int handY = MARGIN;
    int startX = MARGIN;

    for (int i = 0; i < hand.size(); i++) {
      int cardX = startX + i * (cardWidth + 10);
      if (x >= cardX && x < cardX + cardWidth
          && y >= handY && y < handY + cardHeight) {
        return i;
      }
    }
    return -1;
  }

  /**
   * Get cell coordinates at given coordinates.
   */
  private int[] getCellAt(int x, int y) {
    int boardY = MARGIN + cardHeight + MARGIN;
    int boardX = MARGIN + SCORE_LABEL_WIDTH;

    int rows = model.getRows();
    int cols = model.getCols();

    for (int row = 0; row < rows; row++) {
      for (int col = 0; col < cols; col++) {
        int cellX = boardX + col * cellSize;
        int cellY = boardY + row * cellSize;
        if (x >= cellX && x < cellX + cellSize
            && y >= cellY && y < cellY + cellSize) {
          return new int[] {row, col};
        }
      }
    }
    return null;
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;

    // Recalculate sizes in case this is the first paint or sizes haven't been set
    if (cellSize == DEFAULT_CELL_SIZE && getWidth() > 0) {
      recalculateSizes();
    }

    drawCurrentPlayerIndicator(g2d);
    drawHand(g2d);
    drawBoard(g2d);
  }

  /**
   * Draw the current player indicator.
   */
  private void drawCurrentPlayerIndicator(Graphics2D g) {
    Player.Color currentPlayer = model.getCurrentPlayer();
    g.setFont(new Font("Arial", Font.BOLD, 16));
    g.setColor(Color.BLACK);
    String text = "Current Player: " + currentPlayer;
    g.drawString(text, getWidth() - 200, 20);
  }

  /**
   * Draw the hand.
   */
  private void drawHand(Graphics2D g) {
    List<Card> hand = model.getCurrentHand();
    int y = MARGIN;
    int startX = MARGIN;

    // Scale font sizes based on card size
    int titleFontSize = Math.max(8, cardWidth / 8);
    int detailFontSize = Math.max(7, cardWidth / 10);

    for (int i = 0; i < hand.size(); i++) {
      int x = startX + i * (cardWidth + 10);

      if (i == highlightedCardIndex) {
        g.setColor(HIGHLIGHT_COLOR);
      } else {
        g.setColor(Color.LIGHT_GRAY);
      }
      g.fillRect(x, y, cardWidth, cardHeight);
      g.setColor(Color.BLACK);
      g.drawRect(x, y, cardWidth, cardHeight);

      Card card = hand.get(i);
      g.setFont(new Font("Arial", Font.BOLD, titleFontSize));
      g.drawString(card.getName(), x + 5, y + titleFontSize + 3);
      g.setFont(new Font("Arial", Font.PLAIN, detailFontSize));
      g.drawString("Cost: " + card.getCost(), x + 5, y + titleFontSize + detailFontSize + 6);
      g.drawString("Val: " + card.getValue(), x + 5, y + titleFontSize + 2 * detailFontSize + 9);

      drawInfluence(g, card, x + 5, y + titleFontSize + 3 * detailFontSize + 12,
          model.getCurrentPlayer());
    }
  }

  /**
   * Draw the influence grid for a card.
   */
  private void drawInfluence(Graphics2D g, Card card, int x, int y, Player.Color player) {
    char[][] influence = card.getInfluence();
    int influenceFontSize = Math.max(6, cardWidth / 12);
    g.setFont(new Font("Monospaced", Font.PLAIN, influenceFontSize));

    int lineHeight = influenceFontSize + 2;
    for (int row = 0; row < 5; row++) {
      StringBuilder line = new StringBuilder();
      for (int col = 0; col < 5; col++) {
        int actualCol = (player == Player.Color.BLUE) ? (4 - col) : col;
        line.append(influence[row][actualCol]);
      }
      g.drawString(line.toString(), x, y + row * lineHeight);
    }
  }

  /**
   * Draw the game board.
   */
  private void drawBoard(Graphics2D g) {
    int rows = model.getRows();
    int cols = model.getCols();
    int boardY = MARGIN + cardHeight + MARGIN;
    int boardX = MARGIN + SCORE_LABEL_WIDTH;

    int scoreFontSize = Math.max(8, cellSize / 8);
    g.setFont(new Font("Arial", Font.PLAIN, scoreFontSize));

    for (int row = 0; row < rows; row++) {
      int redScore = model.getRowScore(Player.Color.RED, row);
      int blueScore = model.getRowScore(Player.Color.BLUE, row);

      g.setColor(RED_COLOR);
      g.drawString("R:" + redScore, MARGIN, boardY + row * cellSize + cellSize / 2);
      g.setColor(BLUE_COLOR);
      g.drawString("B:" + blueScore, boardX + cols * cellSize + 10,
          boardY + row * cellSize + cellSize / 2);
    }

    Cell[][] board = model.copyBoard();
    for (int row = 0; row < rows; row++) {
      for (int col = 0; col < cols; col++) {
        drawCell(g, board[row][col], boardX + col * cellSize,
            boardY + row * cellSize, row, col);
      }
    }
  }

  /**
   * Draw a single cell.
   */
  private void drawCell(Graphics2D g, Cell cell, int x, int y, int row, int col) {
    if (row == highlightedCellRow && col == highlightedCellCol) {
      g.setColor(HIGHLIGHT_COLOR);
    } else {
      g.setColor(Color.WHITE);
    }
    g.fillRect(x, y, cellSize, cellSize);
    g.setColor(Color.BLACK);
    g.drawRect(x, y, cellSize, cellSize);

    int cellFontSize = Math.max(8, cellSize / 8);
    int pawnFontSize = Math.max(12, cellSize / 3);
    int ownerBoxSize = Math.max(6, cellSize / 8);

    if (cell.hasCard()) {
      Card card = cell.getCard();
      g.setFont(new Font("Arial", Font.BOLD, cellFontSize));
      g.drawString(card.getName(), x + 5, y + cellFontSize + 3);
      g.drawString("V:" + card.getValue(), x + 5, y + 2 * cellFontSize + 6);

      Player.Color owner = cell.getOwner();
      if (owner == Player.Color.RED) {
        g.setColor(RED_COLOR);
      } else {
        g.setColor(BLUE_COLOR);
      }
      g.fillRect(x + 5, y + cellSize - ownerBoxSize - 5, ownerBoxSize, ownerBoxSize);
    } else if (cell.hasPawns()) {
      Player.Color owner = cell.getOwner();
      if (owner == Player.Color.RED) {
        g.setColor(RED_COLOR);
      } else {
        g.setColor(BLUE_COLOR);
      }
      g.setFont(new Font("Arial", Font.BOLD, pawnFontSize));
      g.drawString(String.valueOf(cell.getPawnCount()),
          x + cellSize / 2 - pawnFontSize / 4, y + cellSize / 2 + pawnFontSize / 3);
    }
  }

  @Override
  public Dimension getPreferredSize() {
    int width = MARGIN * 2 + Math.max(model.getCols() * DEFAULT_CELL_SIZE + 2 * SCORE_LABEL_WIDTH,
        model.getCurrentHand().size() * (DEFAULT_CARD_WIDTH + 10));
    int height = MARGIN * 3 + DEFAULT_CARD_HEIGHT + model.getRows() * DEFAULT_CELL_SIZE;
    return new Dimension(width, height);
  }

  @Override
  public Dimension getMinimumSize() {
    // Minimum size to ensure the game is still playable
    int minCellSize = 40;
    int minCardWidth = 60;
    int minCardHeight = 80;
    int width = MARGIN * 2 + Math.max(model.getCols() * minCellSize + 2 * SCORE_LABEL_WIDTH,
        model.getCurrentHand().size() * (minCardWidth + 10));
    int height = MARGIN * 3 + minCardHeight + model.getRows() * minCellSize;
    return new Dimension(width, height);
  }

  @Override
  public void makeVisible() {
    frame = new JFrame("Sanguine Game");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setLayout(new BorderLayout());
    frame.add(this, BorderLayout.CENTER);
    frame.pack();
    frame.setVisible(true);
    // Request focus so key listeners work
    this.requestFocusInWindow();
  }

  @Override
  public void refresh() {
    repaint();
  }

  @Override
  public void showErrorMessage(String error) {
    JOptionPane.showMessageDialog(frame, error, "Error", JOptionPane.ERROR_MESSAGE);
  }

  @Override
  public void setFeaturesListener(Features feats) {
    this.featuresListener = feats;
  }

  @Override
  public void highlightCard(int index) {
    this.highlightedCardIndex = index;
    repaint();
  }

  @Override
  public void highlightCell(int row, int col) {
    this.highlightedCellRow = row;
    this.highlightedCellCol = col;
    repaint();
  }

  @Override
  public void setTitle(String title) {
    if (frame != null) {
      frame.setTitle(title);
    }
  }
}
