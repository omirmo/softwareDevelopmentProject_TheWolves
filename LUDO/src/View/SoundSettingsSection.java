package View;

import Model.AppSettings;
import Model.Texts;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import java.awt.BorderLayout;
import java.awt.Dimension;

/**
 * One tab of the settings window, with the choices about the sounds and the music.
 *
 * Mute all silences everything. Music and Sound effects turn each part on or off, and each part
 * has its own volume. Every change is saved and heard right away, also during a game, so the
 * player can try a volume and keep it. While Mute all is on, the other choices are greyed out,
 * because they do not count until it is off again.
 *
 * Every tab of the settings window is its own class, so each feature changes only its own file.
 */
public class SoundSettingsSection extends JPanel {

    private final SettingsContext context;
    // The choices shown in the tab. Every change is saved and made the choices of the game.
    private final SoundChoices choices;
    private final SwitchRow muteAllBox = new SwitchRow(Texts.get("sound.muteAll"), false);
    private final SwitchRow musicBox = new SwitchRow(Texts.get("sound.music"), false);
    private final SwitchRow effectsBox = new SwitchRow(Texts.get("sound.effects"), false);
    private final JSlider musicSlider = createVolumeSlider();
    private final JSlider effectsSlider = createVolumeSlider();
    private final JLabel musicVolumeLabel = new JLabel(Texts.get("sound.musicVolume"));
    private final JLabel effectsVolumeLabel = new JLabel(Texts.get("sound.effectsVolume"));

    public SoundSettingsSection(SettingsContext context) {
        super(new BorderLayout(10, 10));
        this.context = context;
        this.choices = SoundChoices.load(context.getSettings());
        setBorder(new Padding(8, 0, 8, 0));

        muteAllBox.setSelected(choices.isMuteAll());
        musicBox.setSelected(choices.isMusicOn());
        effectsBox.setSelected(choices.isEffectsOn());
        musicSlider.setValue(choices.getMusicVolume());
        effectsSlider.setValue(choices.getEffectsVolume());

        muteAllBox.addActionListener(event -> {
            choices.setMuteAll(muteAllBox.isSelected());
            saveAndUse();
        });
        musicBox.addActionListener(event -> {
            choices.setMusicOn(musicBox.isSelected());
            saveAndUse();
        });
        effectsBox.addActionListener(event -> {
            choices.setEffectsOn(effectsBox.isSelected());
            saveAndUse();
        });
        // A slider sends many changes while it is dragged, the choice is saved when it is let go
        musicSlider.addChangeListener(event -> {
            if (!musicSlider.getValueIsAdjusting()) {
                choices.setMusicVolume(musicSlider.getValue());
                saveAndUse();
            }
        });
        effectsSlider.addChangeListener(event -> {
            if (!effectsSlider.getValueIsAdjusting()) {
                choices.setEffectsVolume(effectsSlider.getValue());
                saveAndUse();
                // A short sound lets the player hear the new volume of the sounds
                SoundPlayer.shared().play(SoundEffect.MOVE);
            }
        });

        SettingsColumn column = new SettingsColumn();
        column.addLine(muteAllBox);
        column.addSeparator();
        column.addLine(musicBox);
        column.addSpace(8);
        column.addChoice(musicVolumeLabel, musicSlider);
        column.addSeparator();
        column.addLine(effectsBox);
        column.addSpace(8);
        column.addChoice(effectsVolumeLabel, effectsSlider);
        // The music and the sounds are free to use, the tab says where they come from
        column.addSeparator();
        column.addNote(Texts.get("sound.credits"));
        add(column, BorderLayout.NORTH);
        showWhatCounts();
    }

    private static JSlider createVolumeSlider() {
        JSlider slider = new JSlider(0, SoundPlayer.MAX_VOLUME);
        slider.setPreferredSize(new Dimension(300, 26));
        return slider;
    }

    // Saves the choices, makes them count right away and greys out what Mute all overrides
    private void saveAndUse() {
        choices.save(context.getSettings());
        SoundChoices.use(choices.copy());
        showWhatCounts();
    }

    // While everything is muted the other choices do not count, so they are greyed out
    private void showWhatCounts() {
        boolean open = !choices.isMuteAll();
        musicBox.setEnabled(open);
        effectsBox.setEnabled(open);
        musicSlider.setEnabled(open && choices.isMusicOn());
        musicVolumeLabel.setEnabled(open && choices.isMusicOn());
        effectsSlider.setEnabled(open && choices.isEffectsOn());
        effectsVolumeLabel.setEnabled(open && choices.isEffectsOn());
    }

    /**
     * Uses the saved choices of this tab. The start of the game calls it once, before any screen is
     * made, so the music starts with the main menu unless the player turned it off.
     */
    public static void applySaved(AppSettings settings) {
        SoundChoices.useSaved(settings);
    }
}
