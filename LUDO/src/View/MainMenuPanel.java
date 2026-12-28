package View;

import Model.Texts;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;

/**
 * The main menu, screen S1 of the SRS and of our prototype.
 *
 * It offers the four options of FR MENU 1. Game History opens the saved games, and
 * Question Management opens the login of the administrator first. Settings opens the
 * settings window of the language, the look, the board and the sound. How to Play opens
 * a screen that explains the rules of the game. The switch in the corner changes between
 * the light and the dark look.
 */
public class MainMenuPanel extends JPanel {

    // The size of the logo and of the buttons in a window of the normal size
    private static final int LOGO_SIZE = 210;
    private static final int SMALLEST_LOGO = 80;
    private static final int BUTTON_WIDTH = 320;
    private static final int BUTTON_HEIGHT = 46;

    // New Game is the important button, so only this one is blue
    private final JButton newGameButton = menuButton("menu.newGame", ButtonLook.Kind.IMPORTANT, LineIcon.Sign.PLAY);
    private final JButton howToPlayButton = menuButton("menu.howToPlay", ButtonLook.Kind.NORMAL, LineIcon.Sign.BOOK);
    private final JButton gameHistoryButton = menuButton("menu.history", ButtonLook.Kind.NORMAL,
            LineIcon.Sign.CALENDAR);
    private final JButton questionManagementButton = menuButton("menu.questions", ButtonLook.Kind.NORMAL,
            LineIcon.Sign.LAYERS);
    private final JButton settingsButton = menuButton("settings.button", ButtonLook.Kind.NORMAL, LineIcon.Sign.GEAR);
    private final JButton exitButton = menuButton("menu.exit", ButtonLook.Kind.NORMAL, LineIcon.Sign.EXIT);

    public MainMenuPanel() {
        // Both parts are in the same place of the GridBagLayout. The switch stays in the top corner,
        // and the column with the logo and the buttons stays in the middle.
        super(new GridBagLayout());
        GridBagConstraints corner = new GridBagConstraints();
        corner.gridx = 0;
        corner.gridy = 0;
        corner.anchor = GridBagConstraints.FIRST_LINE_END;
        JPanel switchPlace = new JPanel(new BorderLayout());
        switchPlace.setBorder(new Padding(14, 18, 14, 18));
        switchPlace.add(new ThemeSwitch());
        add(switchPlace, corner);

        JPanel menuColumn = new JPanel();
        menuColumn.setLayout(new BoxLayout(menuColumn, BoxLayout.Y_AXIS));
        menuColumn.setBorder(new Padding(8, 20, 8, 20));
        // The name of the game is part of the logo, so a screen reader gets it as a word
        BrandMark logo = new BrandMark(LOGO_SIZE);
        logo.setToolTipText(Texts.get("menu.title") + ", " + Texts.get("menu.team"));
        // In a low window the logo gets smaller, and the buttons always keep their size
        logo.setMinimumSize(new Dimension(SMALLEST_LOGO, SMALLEST_LOGO));
        menuColumn.add(Box.createVerticalGlue());
        menuColumn.add(centered(logo));
        for (JButton button : new JButton[] {newGameButton, howToPlayButton, gameHistoryButton, questionManagementButton,
                settingsButton, exitButton}) {
            menuColumn.add(Box.createVerticalStrut(8));
            menuColumn.add(centered(button));
        }
        menuColumn.add(Box.createVerticalGlue());
        GridBagConstraints middle = new GridBagConstraints();
        middle.gridx = 0;
        middle.gridy = 0;
        middle.weightx = 1;
        middle.weighty = 1;
        middle.fill = GridBagConstraints.BOTH;
        add(menuColumn, middle);
    }

    // All buttons get the same size so the menu looks like one neat column
    private static JButton menuButton(String textKey, ButtonLook.Kind kind, LineIcon.Sign sign) {
        JButton button = ButtonLook.style(new JButton(Texts.get(textKey)), kind, sign);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 17f));
        button.setIcon(new LineIcon(sign, 22));
        button.setIconTextGap(14);
        button.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));
        button.setMaximumSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));
        return button;
    }

    // The switch lies over the empty side of the column, so Swing must draw both of them every time
    @Override
    public boolean isOptimizedDrawingEnabled() {
        return false;
    }

    // BoxLayout lines components up by their alignment value, so we center each one
    private static Component centered(JComponent component) {
        component.setAlignmentX(Component.CENTER_ALIGNMENT);
        return component;
    }

    public void addNewGameListener(ActionListener listener) {
        newGameButton.addActionListener(listener);
    }

    public void addHowToPlayListener(ActionListener listener) {
        howToPlayButton.addActionListener(listener);
    }

    public void addGameHistoryListener(ActionListener listener) {
        gameHistoryButton.addActionListener(listener);
    }

    public void addQuestionManagementListener(ActionListener listener) {
        questionManagementButton.addActionListener(listener);
    }

    public void addSettingsListener(ActionListener listener) {
        settingsButton.addActionListener(listener);
    }

    public void addExitListener(ActionListener listener) {
        exitButton.addActionListener(listener);
    }
}
