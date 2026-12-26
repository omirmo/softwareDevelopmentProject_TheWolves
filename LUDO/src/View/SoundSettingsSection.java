package View;

import Model.AppSettings;
import Model.Texts;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;

/**
 * One tab of the settings window, with the choices about the sounds and the music.
 *
 * Every tab of the settings window is its own class, so each feature changes only its own file.
 * The choices of this tab are saved in AppSettings, and applySaved uses them when the game starts.
 */
public class SoundSettingsSection extends JPanel {

    public SoundSettingsSection(SettingsContext context) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(new JLabel(Texts.get("settings.comingSoon")), BorderLayout.NORTH);
    }

    /**
     * Uses the saved choices of this tab. The start of the game calls it once, before any screen is made.
     */
    public static void applySaved(AppSettings settings) {
        // The background music starts with the main menu and goes on during the games
        MusicPlayer.shared().start();
    }
}
