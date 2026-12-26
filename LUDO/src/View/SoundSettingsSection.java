package View;

import Model.AppSettings;
import Model.Texts;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import java.awt.BorderLayout;
import java.awt.Component;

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
    private final JCheckBox muteAllBox = new JCheckBox(Texts.get("sound.muteAll"));
    private final JCheckBox musicBox = new JCheckBox(Texts.get("sound.music"));
    private final JCheckBox effectsBox = new JCheckBox(Texts.get("sound.effects"));
    private final JSlider musicSlider = createVolumeSlider();
    private final JSlider effectsSlider = createVolumeSlider();
    private final JLabel musicVolumeLabel = new JLabel(Texts.get("sound.musicVolume"));
    private final JLabel effectsVolumeLabel = new JLabel(Texts.get("sound.effectsVolume"));

    public SoundSettingsSection(SettingsContext context) {
        super(new BorderLayout(10, 10));
        this.context = context;
        this.choices = SoundChoices.load(context.getSettings());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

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

        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(leading(muteAllBox));
        column.add(Box.createVerticalStrut(10));
        column.add(leading(musicBox));
        column.add(leading(musicVolumeLabel));
        column.add(leading(musicSlider));
        column.add(Box.createVerticalStrut(10));
        column.add(leading(effectsBox));
        column.add(leading(effectsVolumeLabel));
        column.add(leading(effectsSlider));
        add(column, BorderLayout.NORTH);
        // The music and the sounds are free to use, the tab says where they come from
        add(new JLabel(Texts.get("sound.credits")), BorderLayout.SOUTH);
        showWhatCounts();
    }

    private static JSlider createVolumeSlider() {
        JSlider slider = new JSlider(0, SoundPlayer.MAX_VOLUME);
        slider.setMajorTickSpacing(25);
        slider.setPaintTicks(true);
        return slider;
    }

    // BoxLayout lines components up by their alignment value, so every item gets the same one.
    // In Hebrew and Arabic a line starts on the right, so the items stand on the right side there
    private static Component leading(JComponent component) {
        component.setAlignmentX(Texts.isRightToLeft() ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
        return component;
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
