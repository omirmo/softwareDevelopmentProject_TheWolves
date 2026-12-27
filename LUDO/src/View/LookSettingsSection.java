package View;

import Model.AppSettings;
import Model.Texts;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;

/**
 * One tab of the settings window, with the choices about the look of the game, like the dark mode,
 * the background, the text size and the avatar.
 *
 * Every tab of the settings window is its own class, so each feature changes only its own file.
 * The choices of this tab are saved in AppSettings, and applySaved uses them when the game starts.
 */
public class LookSettingsSection extends JPanel {

    public LookSettingsSection(SettingsContext context) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel choices = new JPanel();
        choices.setLayout(new BoxLayout(choices, BoxLayout.Y_AXIS));

        // The dark look needs every screen made again, so it can change only when no game runs
        JCheckBox darkBox = new JCheckBox(Texts.get("look.darkMode"), Look.isDark());
        darkBox.addActionListener(event -> chooseDark(context, darkBox.isSelected()));
        choices.add(lineStart(darkBox));
        choices.add(lineStart(new JLabel(Texts.get("look.darkModeNote"))));
        if (context.isGameRunning()) {
            darkBox.setEnabled(false);
            choices.add(Box.createVerticalStrut(6));
            choices.add(lineStart(new JLabel(Texts.get("settings.duringGame"))));
        }

        // The background only repaints the screens, so it can change during a game too
        choices.add(Box.createVerticalStrut(16));
        JPanel backgroundRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        backgroundRow.add(new JLabel(Texts.get("look.background")));
        backgroundRow.add(Box.createHorizontalStrut(10));
        JComboBox<Backdrop> backgroundBox = new JComboBox<>(Backdrop.values());
        backgroundBox.setSelectedItem(Backdrop.current());
        backgroundBox.addActionListener(event -> chooseBackground(context, (Backdrop) backgroundBox.getSelectedItem()));
        backgroundRow.add(backgroundBox);
        choices.add(lineStart(backgroundRow));

        // The text size only scales the open windows again, so it can change during a game too
        choices.add(Box.createVerticalStrut(16));
        JPanel textSizeRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        textSizeRow.add(new JLabel(Texts.get("look.textSize")));
        textSizeRow.add(Box.createHorizontalStrut(10));
        JComboBox<TextSize> textSizeBox = new JComboBox<>(TextSize.values());
        textSizeBox.setSelectedItem(TextSize.current());
        textSizeBox.addActionListener(event -> chooseTextSize(context, (TextSize) textSizeBox.getSelectedItem()));
        textSizeRow.add(textSizeBox);
        choices.add(lineStart(textSizeRow));
        choices.add(lineStart(new JLabel(Texts.get("look.textSizeNote"))));
        add(choices, BorderLayout.NORTH);
    }

    /**
     * Saves the chosen text size, uses it and scales every open window again with it,
     * so the bigger or smaller text shows right away, also in the settings window itself.
     */
    static void chooseTextSize(SettingsContext context, TextSize size) {
        context.getSettings().set(TextSize.SETTING, size.getCode());
        TextSize.setCurrent(size);
        UiScale.rescaleOpenWindows();
    }

    /**
     * Saves the chosen background, uses it and repaints every open window with it.
     */
    static void chooseBackground(SettingsContext context, Backdrop backdrop) {
        context.getSettings().set(Backdrop.SETTING, backdrop.getCode());
        Backdrop.setCurrent(backdrop);
        for (Window window : Window.getWindows()) {
            window.repaint();
        }
    }

    // BoxLayout lines components up by their alignment value, so every row gets the same one.
    // In Hebrew and Arabic a line starts on the right, so the rows stand on the right side there
    private static Component lineStart(JComponent component) {
        component.setAlignmentX(Texts.isRightToLeft() ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
        return component;
    }

    /**
     * Saves the choice of the dark look, turns it on or off and makes the screens again with it.
     */
    static void chooseDark(SettingsContext context, boolean darkLook) {
        context.getSettings().setBoolean(Look.DARK_SETTING, darkLook);
        Look.useDark(darkLook);
        context.rebuildScreens();
    }

    /**
     * Uses the saved choices of this tab. The start of the game calls it once, before any screen is made.
     */
    public static void applySaved(AppSettings settings) {
        Backdrop.setCurrent(Backdrop.saved(settings));
        // The main window reads the text size when it scales its screens for the first time
        TextSize.setCurrent(TextSize.saved(settings));
        // The light look is the look the game already starts with, so only the dark look changes anything
        if (Look.isDarkSaved(settings)) {
            Look.useDark(true);
        }
    }
}