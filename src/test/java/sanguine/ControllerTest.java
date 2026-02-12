package sanguine;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;
import sanguine.strategy.MockController;
import sanguine.strategy.MockPlayerLog;
import sanguine.strategy.MockView;


/**
 * Testing the controller to ensure that clicking the board and making
 * a confirmed moved logs correctly and refreshing the view for players occurs.
 */
public class ControllerTest {

  /**
   * Create a new mock controller, view, and playerLog and make a legal move. Test
   * to ensure the controller logs the confirmed move then refreshes the view after
   * the move is confirmed by confirmMove()
   */
  @Test
  public void playCardAndRefreshView() {
    MockController model = new MockController();
    MockView view = new MockView();
    MockPlayerLog player = new MockPlayerLog();

    model.hand = List.of(new Card("A", 1, 1, new char[5][5]));
    model.isLegal.put("0,1,2", true);

    SanguineController controller = new SanguineController(model, player, view, Player.Color.RED);

    controller.turnChanged(Player.Color.RED);

    view.listener.cardClicked(0);
    view.listener.cellClicked(1, 2);
    view.listener.confirmMove();

    assertTrue(model.controllerLog.contains("playCard(0,1,2)"));
    assertTrue(view.log.contains("refreshed view"));
  }


  /**
   * Testing to ensure the only way a move is actually made is through confirming the move.
   * This test makes a player click a card, then a cell to play the card, but rather than confirm
   * the move, it passes the turn. Then checks that playCard was not called and pass was called.
   * The refreshes the view
   */
  @Test
  public void clickCellAndPassTurnWithoutMove() {
    MockController model = new MockController();
    MockView view = new MockView();
    MockPlayerLog player = new MockPlayerLog();

    model.hand = List.of(new Card("A", 1, 1, new char[5][5]));
    model.isLegal.put("0,1,2", true);

    SanguineController controller = new SanguineController(model, player, view, Player.Color.RED);

    controller.turnChanged(Player.Color.RED);

    view.listener.cardClicked(0);
    view.listener.cellClicked(1, 2);
    view.listener.passTurn();

    assertFalse(model.controllerLog.contains("playCard(0,1,2)"));
    assertTrue(model.controllerLog.contains("pass()"));
    assertTrue(view.log.contains("refreshed view"));
  }


  /**
   * Test to ensure that players out of turn cannot mess with the model.
   */
  @Test
  public void notPlayerTurnIsIgnored() {
    MockController model = new MockController();
    MockPlayerLog player = new MockPlayerLog();
    MockView view = new MockView();
    SanguineController controller =
        new SanguineController(model, player, view, Player.Color.RED);

    controller.turnChanged(Player.Color.BLUE);

    view.listener.cardClicked(0);
    view.listener.cellClicked(1, 1);
    view.listener.confirmMove();
    view.listener.passTurn();

    //none should pass because it is trying to mutate board out of turn.
    assertFalse(model.controllerLog.contains("playCard"));
    assertFalse(model.controllerLog.contains("pass()"));
    assertFalse(view.log.contains("highlightCard"));
    assertFalse(view.log.contains("highlightCell"));
  }


}
