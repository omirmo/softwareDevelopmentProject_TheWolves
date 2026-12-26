package Model;

/**
 * One thing that happened in the game, sent by GameSession to everybody who listens.
 *
 * The event carries a short message in the chosen language that is ready to show to the players,
 * the same way our exceptions carry messages for the user. Listeners may also look at the type, for
 * example to open a window only for some events. An event never changes after it was made.
 */
public final class GameEvent {

    private final GameEventType type;
    private final Player player;
    private final String message;

    public GameEvent(GameEventType type, Player player, String message) {
        if (type == null || message == null) {
            throw new IllegalArgumentException("A game event needs a type and a message.");
        }
        this.type = type;
        this.player = player;
        this.message = message;
    }

    public GameEventType getType() {
        return type;
    }

    /**
     * The player the event is about, usually the current player.
     */
    public Player getPlayer() {
        return player;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return type + " " + message;
    }
}
