package sanguine.strategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import sanguine.Card;
import sanguine.Cell;
import sanguine.Player;
import sanguine.ReadOnlySanguineModel;


/**
 * Mock model for Sanguine that prints out each method that was used, helpful for the transcript.
 * Creates a scenario of the game to be played, used in testing.
 */
public class MockSanguineModel implements ReadOnlySanguineModel {

  public final List<String> log = new ArrayList<>();

  public List<Card> hand = new ArrayList<>();
  public Map<String, Boolean> isLegal = new HashMap<>();
  public Map<String, Integer> rowScores = new HashMap<>();
  public int rows = 3;
  public int cols = 5;

  @Override
  public boolean isGameOver() {
    return false;
  }

  @Override
  public Player.Color getCurrentPlayer() {
    return Player.Color.RED;
  }

  @Override
  public Player.Color getWinner() {
    return null;
  }

  @Override
  public Player.Color getCellOwner(int row, int col) {
    return null;
  }

  @Override
  public int getCellPawnCount(int row, int col) {
    return 0;
  }

  @Override
  public Card getCellCard(int row, int col) {
    return null;
  }

  @Override
  public int getRowScore(Player.Color color, int row) {
    String key = color + ":" + row;
    log.add("getRowScore(" + key + ")");
    return rowScores.getOrDefault(key, 0);
  }

  @Override
  public int getTotalScore(Player.Color color) {
    return 0;
  }

  @Override
  public List<Card> getCurrentHand() {
    log.add("getCurrentHand()");
    return hand;
  }

  @Override
  public int getRows() {
    log.add("getRows()");
    return rows;
  }

  @Override
  public int getCols() {
    log.add("getCols()");
    return cols;
  }

  @Override
  public boolean isLegalMove(int cardIndex, int row, int col) {
    String key = cardIndex + "," + row + "," + col;
    log.add("isLegal(" + key + ")");
    return isLegal.getOrDefault(key, false);
  }

  @Override
  public Cell[][] copyBoard() {
    return new Cell[0][0];
  }
}
