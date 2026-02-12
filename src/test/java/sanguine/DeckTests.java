package sanguine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;
import org.junit.Test;

/**
 * Tests for the ReadsDeck class.
 */
public class DeckTests {

  // reading valid deck file
  @Test
  public void testReadValidDeckFile() throws FileNotFoundException {
    String path = "docs" + File.separator + "example.deck";
    File deckFile = new File(path);
    List<Card> deck = ReadsDeck.readDeck(deckFile);
    assertEquals(15, deck.size());
  }

  // card parsing is correct
  @Test
  public void testCardParsedCorrectly() throws FileNotFoundException {
    String path = "docs" + File.separator + "example.deck";
    File deckFile = new File(path);
    List<Card> deck = ReadsDeck.readDeck(deckFile);
    Card lastCard = deck.get(deck.size() - 1);
    assertEquals("Rider", lastCard.getName());
    assertEquals(3, lastCard.getCost());
    assertEquals(5, lastCard.getValue());
    assertEquals('C', lastCard.getInfluence()[2][2]);
  }

  // deck has enough cards for 3x5 board
  @Test
  public void testDeckHasEnoughCardsForBoard() throws FileNotFoundException {
    String path = "docs" + File.separator + "example.deck";
    File deckFile = new File(path);
    List<Card> deck = ReadsDeck.readDeck(deckFile);
    assertTrue(deck.size() >= 15);
  }

  //file not found throws exception
  @Test(expected = FileNotFoundException.class)
  public void testFileNotFoundThrowsException() throws FileNotFoundException {
    File nonExistentFile = new File("nonexistent.deck");
    ReadsDeck.readDeck(nonExistentFile);
  }
}
