package View;

import Model.AppSettings;
import Model.Language;
import Model.Texts;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;

/**
 * One tab of the settings window, with the choice of the language of the screens.
 *
 * Every tab of the settings window is its own class, so each feature changes only its own file.
 * The list shows every language by its own name, so a player who does not read the language
 * that is shown now still finds their own language. The choice is saved in AppSettings as soon as
 * it is made, and then every screen is made again in the new language.
 * During a game the list is turned off, because making the screens again would end the game.
 */
public class LanguageSettingsSection extends JPanel {

    // The name of the choice in the saved settings file, the value is the code of the language like he
    public static final String SETTING_NAME = "language";

    private final JComboBox<Language> languageChoice = new JComboBox<>(Language.values());

    public LanguageSettingsSection(SettingsContext context) {
        super(new BorderLayout(10, 10));
        setBorder(new Padding(8, 0, 8, 0));

        SettingsColumn column = new SettingsColumn();
        // The language of the screens right now is the one chosen in the list
        languageChoice.setSelectedItem(Texts.getLanguage());
        languageChoice.setPreferredSize(new Dimension(170, 38));
        column.addChoice(SettingsColumn.newName(Texts.get("settings.language.label")), languageChoice);
        column.addSpace(6);
        // During a game the list is off and the note says why, otherwise the note tells what a choice does
        column.addNote(Texts.get(context.isGameRunning() ? "settings.duringGame" : "settings.language.note"));
        add(column, BorderLayout.NORTH);
        languageChoice.setEnabled(!context.isGameRunning());
        // The listener comes after the first choice above, so opening the tab changes nothing
        languageChoice.addActionListener(event -> chooseLanguage(context, (Language) languageChoice.getSelectedItem()));
    }

    // Saves the new language, uses it for the texts and makes every screen again in it
    private static void chooseLanguage(SettingsContext context, Language language) {
        if (language == null || language == Texts.getLanguage() || context.isGameRunning()) {
            return;
        }
        context.getSettings().set(SETTING_NAME, language.getCode());
        Texts.setLanguage(language);
        context.rebuildScreens();
    }

    /**
     * The list of the languages, so the tests can choose one like a player does.
     */
    JComboBox<Language> getLanguageChoice() {
        return languageChoice;
    }

    /**
     * Uses the saved language. The start of the game calls it once, before any screen is made.
     * A missing or unknown code gives English.
     */
    public static void applySaved(AppSettings settings) {
        Texts.setLanguage(Language.fromCode(settings.get(SETTING_NAME, Language.ENGLISH.getCode())));
    }
}
