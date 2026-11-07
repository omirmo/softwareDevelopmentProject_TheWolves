package View;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;

/**
 * A simple screen for a menu option that is planned for a later iteration.
 *
 * It shows a title, one sentence that explains when the real screen comes, and a Back
 * button. We use it for Game History and Question Management, so every menu option
 * already opens a screen and the user is never stuck, as FR MENU 2 asks.
 */
public class PlaceholderPanel extends JPanel {

    private final JButton backButton = new JButton("Back");

    public PlaceholderPanel(String title, String explanation) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 22f));
        add(titleLabel, BorderLayout.NORTH);
        add(new JLabel(explanation), BorderLayout.CENTER);

        JPanel buttonArea = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonArea.add(backButton);
        add(buttonArea, BorderLayout.SOUTH);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }
}
