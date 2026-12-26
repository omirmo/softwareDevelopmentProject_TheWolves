package Model;

/**
 * E5, chance 30 percent. The player misses the next turn. An extra roll that a 6 already gave
 * is still played now, the skip only hits the next turn of the player, see FR DICE 11.
 */
public class MissNextTurnSurprise implements SurpriseEffect {

    @Override
    public String getName() {
        return Texts.get("surprise.missNextTurn");
    }

    @Override
    public int getChancePercent() {
        return 30;
    }

    @Override
    public MoveResult apply(GameSession game, GamePiece piece) {
        game.skipNextTurnOfCurrentPlayer();
        return null;
    }
}
