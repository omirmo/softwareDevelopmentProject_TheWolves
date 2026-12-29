package View;

import Model.AdminAccount;
import Model.Texts;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * The window that asks the administrator for a new password.
 *
 * It opens after the first login with the default password, see FR ADMIN 10.
 * The new password is typed twice, so a typing mistake is found before the password is saved.
 * The rules of a good password are checked by the model, not here.
 */
public class NewPasswordDialog extends JDialog {

    private final JPasswordField newPasswordField = new JPasswordField(18);
    private final JPasswordField repeatField = new JPasswordField(18);
    private final JLabel problemLabel = new ShadeLabel(" ", Shade.DANGER);
    // Stays null when the window is closed without pressing Save
    private String chosenPassword;

    public NewPasswordDialog(JFrame owner) {
        super(owner, Texts.get("password.title"), true);
        JPanel content = new JPanel(new BorderLayout(10, 10));

        JPanel fields = new JPanel(new GridLayout(5, 1, 4, 4));
        fields.add(new JLabel(Texts.get("password.newLabel", AdminAccount.MIN_PASSWORD_LENGTH)));
        fields.add(newPasswordField);
        fields.add(new JLabel(Texts.get("password.repeat")));
        fields.add(repeatField);
        fields.add(problemLabel);
        content.add(new NoteText(Texts.get("password.firstLogin"), Shade.MUTED, 380), BorderLayout.NORTH);
        content.add(fields, BorderLayout.CENTER);

        JButton saveButton = ButtonLook.style(new JButton(Texts.get("password.save")),
                ButtonLook.Kind.IMPORTANT, null);
        JButton cancelButton = new JButton(Texts.get("common.cancel"));
        saveButton.addActionListener(event -> keepPasswordIfBothMatch());
        cancelButton.addActionListener(event -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        buttons.add(saveButton);
        buttons.add(cancelButton);
        content.add(buttons, BorderLayout.SOUTH);

        DialogCard.dress(this, Texts.get("password.title"), content, true);
        // The panels inside show the card behind them
        BackdropPanel.setPanelsSeeThrough(content, true);
        getRootPane().setDefaultButton(saveButton);
        // The window grows with the main window, so its text is as easy to read as the screens
        UiScale.apply(getContentPane(), UiScale.getCurrentFactor());
        // In Hebrew and Arabic the window starts on the right
        TextDirection.applyTo(getRootPane());
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // The window closes only when both fields hold the same text
    private void keepPasswordIfBothMatch() {
        String first = new String(newPasswordField.getPassword());
        String second = new String(repeatField.getPassword());
        if (!first.equals(second)) {
            problemLabel.setText(Texts.get("password.notSame"));
            return;
        }
        chosenPassword = first;
        dispose();
    }

    /**
     * Opens the window and waits. Returns the new password, or null when the window was cancelled.
     */
    public String askForNewPassword() {
        setVisible(true);
        return chosenPassword;
    }
}
