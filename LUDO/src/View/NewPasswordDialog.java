package View;

import javax.swing.BorderFactory;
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
    private final JLabel problemLabel = new JLabel(" ");
    // Stays null when the window is closed without pressing Save
    private String chosenPassword;

    public NewPasswordDialog(JFrame owner) {
        super(owner, "Choose a new password", true);
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel fields = new JPanel(new GridLayout(6, 1, 4, 4));
        fields.add(new JLabel("This is the first login with the default password. Please choose a new one."));
        fields.add(new JLabel("New password, at least 8 characters and no spaces"));
        fields.add(newPasswordField);
        fields.add(new JLabel("Type the new password again"));
        fields.add(repeatField);
        fields.add(problemLabel);
        content.add(fields, BorderLayout.CENTER);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(event -> keepPasswordIfBothMatch());
        cancelButton.addActionListener(event -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(saveButton);
        buttons.add(cancelButton);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        getRootPane().setDefaultButton(saveButton);
        // The window grows with the main window, so its text is as easy to read as the screens
        UiScale.apply(getContentPane(), UiScale.getCurrentFactor());
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // The window closes only when both fields hold the same text
    private void keepPasswordIfBothMatch() {
        String first = new String(newPasswordField.getPassword());
        String second = new String(repeatField.getPassword());
        if (!first.equals(second)) {
            problemLabel.setText("The two passwords are not the same, please type them again.");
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
