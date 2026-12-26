package Model;

/**
 * E4, chance 30 percent. The piece moves back 3 squares with the normal rules, so it can
 * capture a single piece of another player and stops before a block, see FR SURP 4.
 */
public class BackThreeSurprise implements SurpriseEffect {

    private static final int STEPS_BACK = 3;

    @Override
    public String getName() {
        return Texts.get("surprise.backThree");
    }

    @Override
    public int getChancePercent() {
        return 30;
    }

    @Override
    public MoveResult apply(GameSession game, GamePiece piece) {
        return game.movePieceBack(piece, STEPS_BACK);
    }
}
