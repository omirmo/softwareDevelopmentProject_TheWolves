package View;

import javax.swing.JDialog;
import javax.swing.JFrame;

/**
 * A small card with a message of the game, or with a question that is answered with Yes or No.
 *
 * It takes the place of the plain popups of Java, so a message looks like the other windows of the
 * game. The game waits until the window is closed.
 */
public class MessageDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    // True only after a click on Yes. Closing the window in another way is a No.
    private boolean yes;

    public MessageDialog(JFrame owner, String title, String message, LineIcon.Sign sign) {
        super(owner, title, true);
        MessagePanel content = new MessagePanel(message, sign, this::keepAnswerAndClose);
        DialogCard.dress(this, title, content, true);
        // The panels inside show the card behind them
        BackdropPanel.setPanelsSeeThrough(content, true);
        getRootPane().setDefaultButton(content.getFirstButton());
        // The window grows with the main window, so its text is as easy to read as the screens
        UiScale.apply(getContentPane(), UiScale.getCurrentFactor());
        // In Hebrew and Arabic the window starts on the right
        TextDirection.applyTo(getRootPane());
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
        // The Enter key means Yes or OK in every language, also when the buttons stand the other way around
        content.getFirstButton().requestFocusInWindow();
    }

    private void keepAnswerAndClose(boolean answer) {
        yes = answer;
        dispose();
    }

    /**
     * Opens the window and waits until it is closed. Returns true when Yes was chosen.
     */
    public boolean ask() {
        setVisible(true);
        return yes;
    }
}
