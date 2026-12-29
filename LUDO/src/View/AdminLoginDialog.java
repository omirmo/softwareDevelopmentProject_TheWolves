package View;

import Model.Texts;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * Screen S7, the administrator login window.
 *
 * It asks for the administrator password before the question management opens, see FR MENU 3.
 * The window only collects the password. Checking it is the job of the model, and the
 * controller shows what happened. The typed characters are shown as dots.
 */
public class AdminLoginDialog extends JDialog {

    private final JPasswordField passwordField = new JPasswordField(18);
    // Stays null when the window is closed without pressing Log In
    private String typedPassword;

    public AdminLoginDialog(JFrame owner) {
        // true makes the window modal, so the menu waits until the window is closed
        super(owner, Texts.get("login.title"), true);
        JPanel content = new JPanel(new BorderLayout(10, 10));

        JPanel fields = new JPanel(new BorderLayout(10, 10));
        fields.add(new NoteText(Texts.get("login.prompt"), Shade.MUTED, 380), BorderLayout.NORTH);
        fields.add(passwordField, BorderLayout.CENTER);
        content.add(fields, BorderLayout.CENTER);

        JButton logInButton = ButtonLook.style(new JButton(Texts.get("login.logIn")),
                ButtonLook.Kind.IMPORTANT, null);
        JButton cancelButton = new JButton(Texts.get("common.cancel"));
        logInButton.addActionListener(event -> keepPasswordAndClose());
        // Pressing Enter in the field is the same as pressing Log In
        passwordField.addActionListener(event -> keepPasswordAndClose());
        cancelButton.addActionListener(event -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        buttons.add(logInButton);
        buttons.add(cancelButton);
        content.add(buttons, BorderLayout.SOUTH);

        DialogCard.dress(this, Texts.get("login.title"), content, true);
        // The panels inside show the card behind them
        BackdropPanel.setPanelsSeeThrough(content, true);
        getRootPane().setDefaultButton(logInButton);
        // The window grows with the main window, so its text is as easy to read as the screens
        UiScale.apply(getContentPane(), UiScale.getCurrentFactor());
        // In Hebrew and Arabic the window starts on the right
        TextDirection.applyTo(getRootPane());
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void keepPasswordAndClose() {
        typedPassword = new String(passwordField.getPassword());
        dispose();
    }

    /**
     * Opens the window and waits. Returns the typed password, or null when the window was cancelled.
     */
    public String askForPassword() {
        setVisible(true);
        return typedPassword;
    }
}
