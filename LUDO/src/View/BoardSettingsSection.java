package View;

import Model.AppSettings;
import Model.Texts;

import javax.swing.JPanel;
import java.awt.BorderLayout;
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
        setBorder(new Padding(8, 0, 8, 0));
        SettingsColumn choices = new SettingsColumn();

        SwitchRow colorblindBox = new SwitchRow(Texts.get("board.colorblind"), BoardOptions.isColorblind());
        colorblindBox.addActionListener(event -> {
            BoardOptions.setColorblind(context.getSettings(), colorblindBox.isSelected());
            repaintAllWindows();
        });
        addChoice(choices, colorblindBox, Texts.get("board.colorblind.help"));

        SwitchRow animationsBox = new SwitchRow(Texts.get("board.animations"), BoardOptions.isAnimations());
        animationsBox.addActionListener(event -> BoardOptions.setAnimations(context.getSettings(), animationsBox.isSelected()));
        choices.addSeparator();
        addChoice(choices, animationsBox, Texts.get("board.animations.help"));

        SwitchRow marksBox = new SwitchRow(Texts.get("board.marks"), BoardOptions.isMarks());
        marksBox.addActionListener(event -> {
            BoardOptions.setMarks(context.getSettings(), marksBox.isSelected());
            repaintAllWindows();
        });
        choices.addSeparator();
        addChoice(choices, marksBox, Texts.get("board.marks.help"));

        add(choices, BorderLayout.NORTH);
    }

    // Adds a switch with a short line under it that explains what it does
    private static void addChoice(SettingsColumn choices, SwitchRow row, String explanation) {
        choices.addLine(row);
        choices.addSpace(2);
        choices.addNote(explanation);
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
