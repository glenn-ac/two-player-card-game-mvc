package sanguine.strategy;

import java.util.ArrayList;
import java.util.List;
import sanguine.view.Features;
import sanguine.view.SanguineView;


/**
 * MockView is mocking the view that logs the calls made to the view that would alter the view.
 * It enables us to be able to Test that the view is being changed without the actual GUI view
 * application.
 *
 */
public class MockView implements SanguineView {

  public final List<String> log = new ArrayList<>();
  public Features listener;
  public String lastError = "";
  public String lastTitle = "";

  @Override
  public void setFeaturesListener(Features features) {
    this.listener = features;
    log.add("setFeaturesListener");
  }

  @Override
  public void highlightCard(int index) {
    log.add("highlightCard(" + index + ")");
  }

  @Override
  public void highlightCell(int row, int col) {
    log.add("highlightCell(" + row + "," + col + ")");
  }

  @Override
  public void showErrorMessage(String message) {
    lastError = message;
    log.add("showErrorMessage(" + message + ")");
  }


  @Override
  public void makeVisible() {

  }

  @Override
  public void refresh() {
    log.add("refreshed view");
  }

  @Override
  public void setTitle(String title) {
    lastTitle = title;
    log.add("setTitle(" + title + ")");
  }
}
