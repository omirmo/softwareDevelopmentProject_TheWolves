package Model;

/**
 * E3, chance 10 percent. The piece that landed on the surprise square goes back to its castle.
 */
public class ReturnToCastleSurprise implements SurpriseEffect {

    @Override
    public String getName() {
        return "Back to the castle";
    }

    @Override
    public int getChancePercent() {
        return 10;
    }

    @Override
    public MoveResult apply(GameSession game, GamePiece piece) {
        game.sendPieceToCastle(piece);
        return null;
    }
}
