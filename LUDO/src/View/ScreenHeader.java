package View;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

/**
 * The top line of a screen in our design. The logo and the title of the screen stand at the start,
 * and the switch between light and dark stands at the end. A screen can add more parts before the
 * switch, like the list of players in the history.
 */
public class ScreenHeader extends JPanel {

    private static final long serialVersionUID = 1L;

    public ScreenHeader(String title, JComponent... partsBeforeTheSwitch) {
        super(new BorderLayout());
        setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 26f));
        titleLabel.setBorder(new Padding(0, 6, 0, 6));
        add(inOneLine(new BrandMark(58)), BorderLayout.LINE_START);
        // The title gets the place that is left, so in a narrow window it is cut and never covers the other parts
        add(titleLabel, BorderLayout.CENTER);

        JComponent[] end = new JComponent[partsBeforeTheSwitch.length + 1];
        System.arraycopy(partsBeforeTheSwitch, 0, end, 0, partsBeforeTheSwitch.length);
        end[partsBeforeTheSwitch.length] = new ThemeSwitch();
        add(inOneLine(end), BorderLayout.LINE_END);
    }

    // Puts the parts next to each other, all in the middle of the height of the line
    private static JPanel inOneLine(JComponent... parts) {
        JPanel line = new JPanel(new GridBagLayout());
        line.setOpaque(false);
        GridBagConstraints place = new GridBagConstraints();
        for (Component part : parts) {
            JPanel withSpace = new JPanel(new BorderLayout());
            withSpace.setOpaque(false);
            withSpace.setBorder(new Padding(0, 6, 0, 6));
            withSpace.add(part);
            line.add(withSpace, place);
        }
        return line;
    }
}
