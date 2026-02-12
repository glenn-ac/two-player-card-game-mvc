package sanguine.strategy;

import java.util.ArrayList;
import java.util.List;
import sanguine.Player;
import sanguine.SanguinePlayer;
import sanguine.view.Features;


/**
 * Mock for the player that allows for testing to ensure it knows when turns
 * are passed and that the listener is actually listening.
 */
public class MockPlayerLog implements SanguinePlayer {
  public final List<String> log = new ArrayList<>();
  public Features listener;

  @Override
  public void setPlayerActionsListener(Features listener) {
    this.listener = listener;
    log.add("setPlayerActionsListener");
  }

  @Override
  public void yourTurn() {
    log.add("yourTurn");
  }

  @Override
  public Player.Color getColor() {
    return null;
  }
}
