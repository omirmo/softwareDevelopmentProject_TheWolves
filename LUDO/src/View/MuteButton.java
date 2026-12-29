package View;

import Model.AppSettings;
import Model.Texts;

import javax.swing.JButton;

/**
 * The quick mute button of the game screen. One click silences the music and the sounds, a second
 * click brings back what the player chose in the Sound tab of the settings window.
 *
 * The button listens to the sound choices, so it always shows the right text, also after the
 * player changed Mute all in the settings window.
 */
public class MuteButton extends JButton {

    // Shows the current state again after every change of the sound choices
    private final Runnable showState = this::showState;

    public MuteButton() {
        addActionListener(event -> switchMute());
        showState();
    }

    private void switchMute() {
        SoundChoices choices = SoundChoices.current().copy();
        choices.setMuteAll(!choices.isMuteAll());
        choices.save(AppSettings.shared());
        SoundChoices.use(choices);
    }

    // The text says what a click does, Mute while sound is on and Unmute while it is muted
    private void showState() {
        boolean muted = SoundChoices.current().isMuteAll();
        setText(muted ? Texts.get("sound.unmute") : Texts.get("sound.mute"));
        // The icon shows the same as the words, what the click does
        setIcon(new LineIcon(muted ? LineIcon.Sign.SPEAKER : LineIcon.Sign.MUTED, 16));
    }

    // The button listens only while it is on a screen, so an old window that was made again
    // does not keep listening
    @Override
    public void addNotify() {
        super.addNotify();
        SoundChoices.addChangeListener(showState);
        showState();
    }

    @Override
    public void removeNotify() {
        SoundChoices.removeChangeListener(showState);
        super.removeNotify();
    }
}
