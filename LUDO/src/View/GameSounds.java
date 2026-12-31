package View;

import Model.GameEvent;
import Model.GameEventListener;
import Model.GameEventType;

/**
 * Plays a sound for the things that happen in a game, like a roll, a capture or the end.
 *
 * It is one more observer of the game, like the game screen. It hears every event of the game and
 * chooses the sound by the type of the event, never by its text, because the text changes with
 * the language. The event of an answer does not say if the answer was right, so the game
 * controller tells us that by itself with playAnswer.
 */
public class GameSounds implements GameEventListener {

    private final EffectPlayer player;

    public GameSounds(EffectPlayer player) {
        if (player == null) {
            throw new IllegalArgumentException("The game sounds need something that plays them.");
        }
        this.player = player;
    }

    /**
     * The sound of one kind of event, or null when that event has no sound. Most events of a turn
     * already come with a roll or a move, so they stay quiet and the game does not get noisy.
     */
    public static SoundEffect effectFor(GameEventType type) {
        if (type == null) {
            return null;
        }
        switch (type) {
            case DICE_ROLLED:
                return SoundEffect.DICE;
            case PIECE_MOVED:
                return SoundEffect.MOVE;
            case PIECE_CAPTURED:
                return SoundEffect.CAPTURE;
            case BLOCK_STOPPED_PIECE:
                return SoundEffect.BLOCK;
            case PIECE_FINISHED:
                return SoundEffect.FINISH;
            case QUESTION_ASKED:
                return SoundEffect.QUESTION;
            case SURPRISE_DRAWN:
                return SoundEffect.SURPRISE;
            case PLAYER_FINISHED:
                return SoundEffect.PLAYER_DONE;
            case GAME_OVER:
                return SoundEffect.GAME_OVER;
            default:
                return null;
        }
    }

    /**
     * Called by the game for every event. Plays the sound of the event, if it has one.
     */
    @Override
    public void onGameEvent(GameEvent event) {
        SoundEffect effect = effectFor(event.getType());
        if (effect != null) {
            player.play(effect);
        }
    }

    /**
     * Plays the sound of one step of a piece. The squares on the way have a light sound, and the
     * last square has the full sound of a piece that is put down.
     */
    public void playStep(boolean lastSquare) {
        player.play(lastSquare ? SoundEffect.MOVE : SoundEffect.STEP);
    }

    /**
     * Plays the sound of a right or a wrong answer.
     */
    public void playAnswer(boolean correct) {
        player.play(correct ? SoundEffect.CORRECT : SoundEffect.WRONG);
    }
}
