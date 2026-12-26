package Model;

/**
 * E1, chance 10 percent. The piece goes straight to the finish, through any block and
 * without an exact roll, see FR SURP 2.
 */
public class DirectFinishSurprise implements SurpriseEffect {

    @Override
    public String getName() {
        return Texts.get("surprise.directFinish");
    }

    @Override
    public int getChancePercent() {
        return 10;
    }

    @Override
    public MoveResult apply(GameSession game, GamePiece piece) {
        game.finishPieceAtOnce(piece);
        return null;
    }
}
