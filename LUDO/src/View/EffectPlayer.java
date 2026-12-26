package View;

/**
 * Anything that can play a short sound of the game. SoundPlayer plays it on the speakers, and the
 * tests use a fake one that only writes down which sound was asked for.
 */
public interface EffectPlayer {

    /**
     * Plays the sound and returns right away.
     */
    void play(SoundEffect effect);
}
