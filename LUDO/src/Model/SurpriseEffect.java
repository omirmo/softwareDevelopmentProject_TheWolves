package Model;

/**
 * One surprise event. This is the Strategy pattern.
 *
 * The SRS lists six events, E1 to E6, and each one does something different. Every event
 * is its own small class with the same method apply. The game draws one of them and calls
 * apply without knowing which event it got, so there is no long chain of if statements, and
 * a new event is added by writing one more class and putting it into the SurpriseDeck.
 */
public interface SurpriseEffect {

    /**
     * The short name of the event that the players see, for example Direct finish.
     */
    String getName();

    /**
     * The chance of this event in percent. All the events of the deck add up to 100.
     */
    int getChancePercent();

    /**
     * Applies the event to the piece that landed on the surprise square. Returns the result
     * when the event moved that piece along its route, so the game can check the new square
     * for the next event, see FR SURP 7. Returns null when the piece did not walk.
     */
    MoveResult apply(GameSession game, GamePiece piece);
}
