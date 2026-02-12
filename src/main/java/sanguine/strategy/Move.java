package sanguine.strategy;


/**
 * A move a player can make, will be placed at the cardIndex.
 *
 * @param row       row of where move is made.
 * @param col       column of where move is made.
 * @param cardIndex place card at.
 */
public record Move(int cardIndex, int row, int col) {
}
