package View;

import Model.AppSettings;
import Model.Texts;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Rectangle;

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
        JPanel content = new JPanel(new BorderLayout());

        addTab("settings.tab.language", LineIcon.Sign.GLOBE, new LanguageSettingsSection(context));
        addTab("settings.tab.look", LineIcon.Sign.PALETTE, new LookSettingsSection(context));
        addTab("settings.tab.board", LineIcon.Sign.GRID, new BoardSettingsSection(context));
        addTab("settings.tab.sound", LineIcon.Sign.SPEAKER, new SoundSettingsSection(context));
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 14f));
        tabs.setSelectedIndex(lastTabIndex);
        tabs.addChangeListener(event -> lastTabIndex = tabs.getSelectedIndex());
        content.add(tabs, BorderLayout.CENTER);

        JButton closeButton = ButtonLook.style(new JButton(Texts.get("settings.close")), ButtonLook.Kind.IMPORTANT, null);
        closeButton.addActionListener(event -> dispose());
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setBorder(new Padding(12, 0, 0, 0));
        buttons.add(closeButton, BorderLayout.LINE_END);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(CardPanel.newLine(), BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        // The window is a card with the logo, its title and a close button at the top
        DialogCard.dress(this, Texts.get("settings.title"), content, true);
        getRootPane().setDefaultButton(closeButton);
        // The panels inside show the card behind them
        BackdropPanel.setPanelsSeeThrough(content, true);
        // The window grows with the main window, so its text is as easy to read as the screens
        UiScale.apply(getContentPane(), UiScale.getCurrentFactor());
        // In Hebrew and Arabic the window starts on the right
        TextDirection.applyTo(getRootPane());
        pack();
        setLocationRelativeTo(owner);
    }

    // Every tab can be scrolled, for the largest text on a small screen
    private void addTab(String textKey, LineIcon.Sign sign, JPanel section) {
        tabs.addTab(Texts.get(textKey), new LineIcon(sign, 17), new ClearScroll(section, false));
    }

    /**
     * Makes the window as big as its content, but never bigger than the free part of the screen.
     * It is also called after the player chose another text size.
     */
    @Override
    public void pack() {
        super.pack();
        Rectangle free = getGraphicsConfiguration().getBounds();
        Insets edges = getToolkit().getScreenInsets(getGraphicsConfiguration());
        int width = Math.min(getWidth(), free.width - edges.left - edges.right);
        int height = Math.min(getHeight(), free.height - edges.top - edges.bottom);
        // A little wider when the content must scroll, so the scroll bar does not cover it
        if (height < getHeight()) {
            width = Math.min(width + UiScale.px(14), free.width - edges.left - edges.right);
        }
        setSize(width, height);
        validate();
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
