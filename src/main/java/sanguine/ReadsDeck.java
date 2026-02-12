package sanguine;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


/**
 * Reads the deck for each card to ensure their format is correct, they have
 * a name, value, cost, and influence that will be used in play. Scans each row to
 * ensure structure of card is correct and each card isn't missing important information.
 */
public class ReadsDeck {


  /**
   * Reads a deck config file as long as it is present. Turns each formated card in the file
   * into a Card object. Ensures the format of the card is correct and has no missing values.
   * If the format is correct, adds it to the deck.
   *
   * @param file file of cards in string format
   * @return the deck list
   * @throws FileNotFoundException no file present, throws
   */
  @SuppressWarnings("checkstyle:VariableDeclarationUsageDistance")
  public static List<Card> readDeck(File file) throws FileNotFoundException {
    List<Card> deck = new ArrayList<Card>();
    Scanner scan = new Scanner(file);
    while (scan.hasNext()) {
      String name = scan.next();
      if (!scan.hasNextInt()) {
        throw new IllegalArgumentException("Card" + name + "has no cost");
      }
      int cost = scan.nextInt();

      if (!scan.hasNextInt()) {
        throw new IllegalArgumentException("Card" + name + "has no value");
      }
      int value = scan.nextInt();
      scan.nextLine();

      char[][] cardGrid = new char[5][5];
      for (int row = 0; row < 5; row++) {
        if (!scan.hasNextLine()) {
          throw new IllegalArgumentException("Invalid grid format for card: " + name);
        }
        //fixed: was calling scan line twice per row. to read length then line,
        // causing every other row to be skipped.
        String line = scan.nextLine().trim();
        if (line.length() != 5) {
          throw new IllegalArgumentException("Grid row length must be 5 for card: " + name);
        }
        cardGrid[row] = line.toCharArray();
      }


      deck.add(new Card(name, cost, value, cardGrid));
    }
    scan.close();
    return deck;
  }
}
