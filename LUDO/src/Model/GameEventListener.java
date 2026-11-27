package Model;

/**
 * Anybody who wants to hear what happens in a game. This is the Observer pattern.
 *
 * GameSession is the subject. It keeps a list of listeners and tells each of them about every
 * event, in the order the events happen. It does not know who listens or what they do with
 * the event, so the model never needs a class of the view or of the controller. For example
 * the game screen listens and writes every message, and more listeners can join later.
 */
public interface GameEventListener {

    /**
     * Called by the game for every event, right after it happened.
     */
    void onGameEvent(GameEvent event);
}
