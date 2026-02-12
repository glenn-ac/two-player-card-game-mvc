package sanguine.strategy;

import java.util.ArrayList;
import java.util.List;
import sanguine.ModelStatusListener;
import sanguine.Player;
import sanguine.SanguineModel;


/**
 * Mock for the controller that allows for us to test the mutable moves on the board.
 * Ensure game changing moves are processed correctly and have the correct inputs.
 */
public class MockController extends MockSanguineModel implements SanguineModel {
  public final List<String> controllerLog = new ArrayList<>();
  public ModelStatusListener listener;

  @Override
  public void startGame(int rows, int cols, Player redPlayer, Player bluePlayer) {
    controllerLog.add("startGame(" + rows + "," + cols + ")");
    this.rows = rows;
    this.cols = cols;
  }

  @Override
  public void playCard(int cardIndex, int row, int col) {
    controllerLog.add("playCard(" + cardIndex + "," + row + "," + col + ")");
  }

  @Override
  public void pass() {
    controllerLog.add("pass()");
  }

  @Override
  public void addModelStatusListener(ModelStatusListener l) {
    controllerLog.add("addModelStatusListener");
    this.listener = l;
  }
}
