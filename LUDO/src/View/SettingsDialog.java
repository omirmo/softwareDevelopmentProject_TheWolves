package View;

import Model.AppSettings;
import Model.Texts;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * The settings window. It opens from the main menu and from the game screen.
 *
 * It has four tabs, Language, Look, Board and Sound. Every tab is its own class, so a feature
 * changes only the file of its own tab. The window only shows the tabs, every tab saves its own
 * choices in AppSettings as soon as the player changes them, so there is no Save button.
 */
public class SettingsDialog extends JDialog {

    // The tab the player looked at last, so the window opens there again, also after the
    // screens were made again in a new language
    private static int lastTabIndex = 0;

    private final JTabbedPane tabs = new JTabbedPane();

    public SettingsDialog(JFrame owner, SettingsContext context) {
        // true makes the window modal, so the screen behind it waits until it is closed
        super(owner, Texts.get("settings.title"), true);
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        tabs.addTab(Texts.get("settings.tab.language"), new LanguageSettingsSection(context));
        tabs.addTab(Texts.get("settings.tab.look"), new LookSettingsSection(context));
        tabs.addTab(Texts.get("settings.tab.board"), new BoardSettingsSection(context));
        tabs.addTab(Texts.get("settings.tab.sound"), new SoundSettingsSection(context));
        tabs.setSelectedIndex(lastTabIndex);
        tabs.addChangeListener(event -> lastTabIndex = tabs.getSelectedIndex());
        content.add(tabs, BorderLayout.CENTER);

        JButton closeButton = new JButton(Texts.get("settings.close"));
        closeButton.addActionListener(event -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        buttons.add(closeButton);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        getRootPane().setDefaultButton(closeButton);
        // The window grows with the main window, so its text is as easy to read as the screens
        UiScale.apply(getContentPane(), UiScale.getCurrentFactor());
        // In Hebrew and Arabic the window starts on the right
        TextDirection.applyTo(getRootPane());
        pack();
        // The tabs fill up as features are added, so the window never starts too small for them
        float factor = UiScale.getCurrentFactor();
        setMinimumSize(new Dimension(Math.round(460 * factor), Math.round(320 * factor)));
        setLocationRelativeTo(owner);
    }

    /**
     * Uses the saved choices of every tab. The start of the game calls it once, before any
     * screen is made, so for example the screens are made in the saved language right away.
     */
    public static void applySavedSettings(AppSettings settings) {
        LanguageSettingsSection.applySaved(settings);
        LookSettingsSection.applySaved(settings);
        BoardSettingsSection.applySaved(settings);
        SoundSettingsSection.applySaved(settings);
    }
}
