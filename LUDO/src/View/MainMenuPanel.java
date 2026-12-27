package View;

import Model.Texts;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;

/**
 * The main menu, screen S1 of the SRS and of our prototype.
 *
 * It offers the four options of FR MENU 1. Game History opens the saved games, and
 * Question Management opens the login of the administrator first. Settings opens the
 * settings window of the language, the look, the board and the sound. How to Play opens
 * a screen that explains the rules of the game.
 */
public class MainMenuPanel extends JPanel {

    private final JButton newGameButton = new JButton(Texts.get("menu.newGame"));
    private final JButton howToPlayButton = new JButton(Texts.get("menu.howToPlay"));
    private final JButton gameHistoryButton = new JButton(Texts.get("menu.history"));
    private final JButton questionManagementButton = new JButton(Texts.get("menu.questions"));
    private final JButton settingsButton = new JButton(Texts.get("settings.button"));
    private final JButton exitButton = new JButton(Texts.get("menu.exit"));

    public MainMenuPanel() {
        // GridBagLayout with a single child keeps that child centered in the panel
        super(new GridBagLayout());

        JPanel menuColumn = new JPanel();
        menuColumn.setLayout(new BoxLayout(menuColumn, BoxLayout.Y_AXIS));
        menuColumn.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(Texts.get("menu.title"));
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 48f));
        JLabel teamLabel = new JLabel(Texts.get("menu.team"));
        teamLabel.setFont(teamLabel.getFont().deriveFont(18f));

        // The logo of Team Wolf stands above the name of the game
        menuColumn.add(centered(new BrandMark(140)));
        menuColumn.add(Box.createVerticalStrut(10));
        menuColumn.add(centered(titleLabel));
        menuColumn.add(centered(teamLabel));
        menuColumn.add(Box.createVerticalStrut(30));
        for (JButton button : new JButton[] {newGameButton, howToPlayButton, gameHistoryButton, questionManagementButton,
                settingsButton, exitButton}) {
            // All buttons get the same size so the menu looks like one neat column
            button.setMaximumSize(new Dimension(260, 40));
            menuColumn.add(centered(button));
            menuColumn.add(Box.createVerticalStrut(10));
        }
        add(menuColumn);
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
