package View;

import Model.GameEvent;
import Model.GameEventType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of GameSounds, the sound that each event of the game plays.
 *
 * The sounds go to a fake player that only writes down which sound was asked for, so nothing is
 * heard while the tests run. Every test method checks one thing only.
 */
public class GameSoundsTest {

    // The sounds that were asked for, in order
    private final List<SoundEffect> played = new ArrayList<>();
    private final GameSounds sounds = new GameSounds(played::add);

    // Sends one event of the given type, the way the game does
    private void send(GameEventType type) {
        sounds.onGameEvent(new GameEvent(type, null, "any message"));
    }

    // SN01. A roll plays the sound of the dice
    @Test
    void aRollPlaysTheDice() {
        send(GameEventType.DICE_ROLLED);

        assertEquals(List.of(SoundEffect.DICE), played);
    }

    // SN02. A move plays the sound of a piece put down
    @Test
    void aMovePlaysTheMoveSound() {
        send(GameEventType.PIECE_MOVED);

        assertEquals(List.of(SoundEffect.MOVE), played);
    }

    // SN03. A capture plays the sound of a hit
    @Test
    void aCapturePlaysTheCaptureSound() {
        send(GameEventType.PIECE_CAPTURED);

        assertEquals(List.of(SoundEffect.CAPTURE), played);
    }

    // SN04. A piece stopped by a Double Block plays the block sound
    @Test
    void aBlockPlaysTheBlockSound() {
        send(GameEventType.BLOCK_STOPPED_PIECE);

        assertEquals(List.of(SoundEffect.BLOCK), played);
    }

    // SN05. A piece that reaches the finish plays a short tune
    @Test
    void aFinishedPiecePlaysTheFinishSound() {
        send(GameEventType.PIECE_FINISHED);

        assertEquals(List.of(SoundEffect.FINISH), played);
    }

    // SN06. A question plays the question sound
    @Test
    void aQuestionPlaysTheQuestionSound() {
        send(GameEventType.QUESTION_ASKED);

        assertEquals(List.of(SoundEffect.QUESTION), played);
    }

    // SN07. A surprise plays the surprise sound
    @Test
    void aSurprisePlaysTheSurpriseSound() {
        send(GameEventType.SURPRISE_DRAWN);

        assertEquals(List.of(SoundEffect.SURPRISE), played);
    }

    // SN08. A player who brings all four pieces home plays a tune
    @Test
    void aFinishedPlayerPlaysATune() {
        send(GameEventType.PLAYER_FINISHED);

        assertEquals(List.of(SoundEffect.PLAYER_DONE), played);
    }

    // SN09. The end of the game plays the end tune
    @Test
    void theEndPlaysTheEndTune() {
        send(GameEventType.GAME_OVER);

        assertEquals(List.of(SoundEffect.GAME_OVER), played);
    }

    // SN10. A correct answer plays the correct sound
    @Test
    void correctAnswerPlaysTheCorrectSound() {
        sounds.playAnswer(true);

        assertEquals(List.of(SoundEffect.CORRECT), played);
    }

    // SN11. A wrong answer plays the wrong sound
    @Test
    void wrongAnswerPlaysTheWrongSound() {
        sounds.playAnswer(false);

        assertEquals(List.of(SoundEffect.WRONG), played);
    }

    // SN12. The turn passing to the next player plays no sound
    @Test
    void passedTurnIsQuiet() {
        send(GameEventType.TURN_PASSED);

        assertTrue(played.isEmpty());
    }

    // SN13. The answer event itself has no sound, the controller plays right or wrong instead
    @Test
    void answerEventHasNoSoundOfItsOwn() {
        assertNull(GameSounds.effectFor(GameEventType.QUESTION_ANSWERED));
    }

    // SN14. A square on the way plays the light tap of a step
    @Test
    void squareOnTheWayPlaysTheStep() {
        sounds.playStep(false);

        assertEquals(List.of(SoundEffect.STEP), played);
    }

    // SN15. The last square plays the sound of a piece put down
    @Test
    void lastSquarePlaysTheMoveSound() {
        sounds.playStep(true);

        assertEquals(List.of(SoundEffect.MOVE), played);
    }
}
