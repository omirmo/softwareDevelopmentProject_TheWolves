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
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Window;

/**
 * One tab of the settings window, with the choices about the board, like the colorblind mode, the
 * animations and the marks on the board.
 *
 * Every tab of the settings window is its own class, so each feature changes only its own file.
 * The choices of this tab are saved in AppSettings, and applySaved uses them when the game starts.
 * The board reads them every time it paints, so they work at once, also during a game.
 */
public class BoardSettingsSection extends JPanel {

    public BoardSettingsSection(SettingsContext context) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel choices = new JPanel();
        choices.setLayout(new BoxLayout(choices, BoxLayout.Y_AXIS));

        JCheckBox colorblindBox = new JCheckBox(Texts.get("board.colorblind"), BoardOptions.isColorblind());
        colorblindBox.addActionListener(event -> {
            BoardOptions.setColorblind(context.getSettings(), colorblindBox.isSelected());
            repaintAllWindows();
        });
        addChoice(choices, colorblindBox, Texts.get("board.colorblind.help"));

        JCheckBox animationsBox = new JCheckBox(Texts.get("board.animations"), BoardOptions.isAnimations());
        animationsBox.addActionListener(event -> BoardOptions.setAnimations(context.getSettings(), animationsBox.isSelected()));
        addChoice(choices, animationsBox, Texts.get("board.animations.help"));

        JCheckBox marksBox = new JCheckBox(Texts.get("board.marks"), BoardOptions.isMarks());
        marksBox.addActionListener(event -> {
            BoardOptions.setMarks(context.getSettings(), marksBox.isSelected());
            repaintAllWindows();
        });
        addChoice(choices, marksBox, Texts.get("board.marks.help"));

        add(choices, BorderLayout.NORTH);
    }

    // Adds a check box with a short line under it that explains what it does
    private static void addChoice(JPanel choices, JCheckBox box, String explanation) {
        choices.add(lineStart(box));
        JLabel help = new JLabel(explanation);
        // The explanation moves a little in, so it is clear which box it belongs to.
        // In Hebrew and Arabic it moves in from the right
        if (Texts.isRightToLeft()) {
            help.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 24));
        } else {
            help.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 0));
        }
        choices.add(lineStart(help));
        choices.add(Box.createVerticalStrut(10));
    }

    // BoxLayout lines components up by their alignment value, so every item gets the same one.
    // In Hebrew and Arabic a line starts on the right, so the items stand on the right side there
    private static Component lineStart(JComponent component) {
        component.setAlignmentX(Texts.isRightToLeft() ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
        return component;
    }

    // The board behind the settings window paints again, so the player sees the change right away
    private static void repaintAllWindows() {
        for (Window window : Window.getWindows()) {
            window.repaint();
        }
    }

    /**
     * Uses the saved choices of this tab. The start of the game calls it once, before any screen is made.
     */
    public static void applySaved(AppSettings settings) {
        BoardOptions.load(settings);
    }
}
