package View;

import Model.Texts;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * A short start screen with the logo of Team Wolf, shown over the main menu when the game opens.
 *
 * It closes by itself after a moment, or right away when the player clicks it. The main menu is
 * already working behind it, so the start screen never makes anybody wait.
 */
public class StartScreen extends JWindow {

    // How long the start screen stays, in milliseconds
    public static final int SHOW_MILLIS = 1600;

    private StartScreen(JFrame owner) {
        super(owner);
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WolfBrand.BADGE_COLOR, 3),
                BorderFactory.createEmptyBorder(24, 40, 24, 40)));
        content.add(new BrandMark(180), BorderLayout.CENTER);
        JLabel nameLabel = new JLabel(Texts.get("look.splash"), SwingConstants.CENTER);
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 22f));
        content.add(nameLabel, BorderLayout.SOUTH);
        setContentPane(content);
        UiScale.apply(getContentPane(), UiScale.getCurrentFactor());
        pack();
        setLocationRelativeTo(owner);
        content.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                dispose();
            }
        });
    }

    /**
     * Shows the start screen in the middle of the given window and closes it after a moment.
     */
    public static void showOver(JFrame owner) {
        StartScreen startScreen = new StartScreen(owner);
        startScreen.setVisible(true);
        Timer closeTimer = new Timer(SHOW_MILLIS, event -> startScreen.dispose());
        closeTimer.setRepeats(false);
        closeTimer.start();
    }
}