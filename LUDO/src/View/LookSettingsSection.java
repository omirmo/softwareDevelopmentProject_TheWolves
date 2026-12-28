package View;

import Model.AppSettings;
import Model.Texts;

import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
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
        setBorder(new Padding(8, 0, 8, 0));
        SettingsColumn choices = new SettingsColumn();

        // The look changes the colors of the open screens at once, so it can change during a game too
        SwitchRow darkRow = new SwitchRow(Texts.get("look.darkMode"), Look.isDark());
        darkRow.addActionListener(event -> chooseDark(context, darkRow.isSelected()));
        choices.addLine(darkRow);
        choices.addSpace(2);
        choices.addNote(Texts.get("look.darkModeNote"));
        choices.addSeparator();

        // The background only repaints the screens, so it can change during a game too
        choices.addLine(SettingsColumn.newName(Texts.get("look.background")));
        choices.addSpace(8);
        choices.addLine(createBackgroundCards(context));
        choices.addSeparator();

        // The text size only scales the open windows again, so it can change during a game too
        JComboBox<TextSize> textSizeBox = new JComboBox<>(TextSize.values());
        textSizeBox.setSelectedItem(TextSize.current());
        textSizeBox.setPreferredSize(new Dimension(190, 38));
        textSizeBox.addActionListener(event -> chooseTextSize(context, (TextSize) textSizeBox.getSelectedItem()));
        choices.addChoice(SettingsColumn.newName(Texts.get("look.textSize")), textSizeBox);
        choices.addSpace(2);
        choices.addNote(Texts.get("look.textSizeNote"));
        add(choices, BorderLayout.NORTH);
    }

    // All the backgrounds with their pictures, three in a row, and only one of them is chosen
    private static JPanel createBackgroundCards(SettingsContext context) {
        JPanel cards = new JPanel(new GridLayout(0, 3, 10, 10));
        ButtonGroup group = new ButtonGroup();
        for (Backdrop backdrop : Backdrop.values()) {
            BackdropCard card = new BackdropCard(backdrop);
            card.setSelected(backdrop == Backdrop.current());
            card.addActionListener(event -> chooseBackground(context, backdrop));
            group.add(card);
            cards.add(card);
        }
        return cards;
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

    /**
     * Saves the choice of the dark look and changes every open window to it.
     */
    static void chooseDark(SettingsContext context, boolean darkLook) {
        Look.choose(context.getSettings(), darkLook);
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
