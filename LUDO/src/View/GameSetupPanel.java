package View;

import Model.DifficultyLevel;
import Model.GameSession;
import Model.Player;
import Model.PlayerColor;
import Model.Texts;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * The game setup screen, screen S2 of the SRS and of our prototype.
 *
 * The players choose how many they are, the difficulty level, and a nickname and a color
 * for each player. This panel only collects the input. It does not check whether the setup
 * is legal. The controller passes the input to the model and the model decides, so every
 * rule lives in one place.
 */
public class GameSetupPanel extends JPanel {

    private final JComboBox<Integer> playerCountBox = new JComboBox<>();
    private final JComboBox<DifficultyLevel> difficultyLevelBox = new JComboBox<>(DifficultyLevel.values());
    private final List<JLabel> playerRowLabels = new ArrayList<>();
    private final List<JTextField> nicknameFields = new ArrayList<>();
    // One avatar list in every row, after the color
    private final List<JComboBox<Integer>> avatarBoxes = new ArrayList<>();
    private final List<JComboBox<PlayerColor>> colorBoxes = new ArrayList<>();
    private final JButton startGameButton = new JButton(Texts.get("setup.start"));
    private final JButton backButton = new JButton(Texts.get("common.back"));

    public GameSetupPanel() {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(Texts.get("setup.title"));
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 22f));
        add(titleLabel, BorderLayout.NORTH);
        add(createFormArea(), BorderLayout.CENTER);
        add(createButtonArea(), BorderLayout.SOUTH);

        // Whenever the player count changes we turn the matching rows on or off
        playerCountBox.addActionListener(event -> updatePlayerRowsForSelectedCount());
        updatePlayerRowsForSelectedCount();
    }

    private JPanel createFormArea() {
        JPanel formArea = new JPanel(new GridBagLayout());
        GridBagConstraints position = new GridBagConstraints();
        position.insets = new Insets(6, 6, 6, 6);
        position.anchor = GridBagConstraints.LINE_START;

        // We read the allowed range from the model so the screen and the rules never disagree
        for (int count = GameSession.MIN_PLAYERS; count <= GameSession.MAX_PLAYERS; count++) {
            playerCountBox.addItem(count);
        }

        position.gridy = 0;
        position.gridx = 0;
        formArea.add(new JLabel(Texts.get("setup.playerCount")), position);
        position.gridx = 1;
        formArea.add(playerCountBox, position);

        position.gridy = 1;
        position.gridx = 0;
        formArea.add(new JLabel(Texts.get("setup.level")), position);
        position.gridx = 1;
        formArea.add(difficultyLevelBox, position);
        position.gridx = 2;
        formArea.add(new JLabel(Texts.get("setup.levelNote")), position);

        // We always build rows for the largest number of players and just turn off the extra ones.
        // That is simpler than adding and removing rows every time the count changes.
        PlayerColor[] allColors = PlayerColor.values();
        for (int playerIndex = 0; playerIndex < GameSession.MAX_PLAYERS; playerIndex++) {
            JLabel rowLabel = new JLabel(Texts.get("setup.player", playerIndex + 1));
            JTextField nicknameField = new JTextField(Player.MAX_NICKNAME_LENGTH);
            JComboBox<PlayerColor> colorBox = new JComboBox<>(allColors);
            // Each row starts with a different color, so the default colors are already valid
            colorBox.setSelectedIndex(playerIndex % allColors.length);
            // Each row also starts with a different avatar, so every player has one without choosing
            JComboBox<Integer> avatarBox = Avatars.newChoiceBox(Avatars.defaultFor(playerIndex));

            position.gridy = playerIndex + 2;
            position.gridx = 0;
            formArea.add(rowLabel, position);
            position.gridx = 1;
            formArea.add(nicknameField, position);
            position.gridx = 2;
            formArea.add(Avatars.sideBySide(colorBox, avatarBox), position);

            playerRowLabels.add(rowLabel);
            nicknameFields.add(nicknameField);
            colorBoxes.add(colorBox);
            avatarBoxes.add(avatarBox);
        }

        position.gridy = GameSession.MAX_PLAYERS + 2;
        position.gridx = 1;
        position.gridwidth = 2;
        formArea.add(new JLabel(Texts.get("setup.nicknameRule", Player.MAX_NICKNAME_LENGTH)), position);
        return formArea;
    }

    private JPanel createButtonArea() {
        JPanel buttonArea = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        buttonArea.add(backButton);
        buttonArea.add(startGameButton);
        return buttonArea;
    }

    private void updatePlayerRowsForSelectedCount() {
        int selectedCount = getSelectedPlayerCount();
        for (int playerIndex = 0; playerIndex < nicknameFields.size(); playerIndex++) {
            boolean rowIsUsed = playerIndex < selectedCount;
            playerRowLabels.get(playerIndex).setEnabled(rowIsUsed);
            nicknameFields.get(playerIndex).setEnabled(rowIsUsed);
            colorBoxes.get(playerIndex).setEnabled(rowIsUsed);
            avatarBoxes.get(playerIndex).setEnabled(rowIsUsed);
        }
    }

    public int getSelectedPlayerCount() {
        return (Integer) playerCountBox.getSelectedItem();
    }

    public DifficultyLevel getSelectedDifficultyLevel() {
        return (DifficultyLevel) difficultyLevelBox.getSelectedItem();
    }

    /**
     * Returns what was typed in the nickname field of the given row. The first row is 0.
     */
    public String getNicknameForPlayer(int playerIndex) {
        return nicknameFields.get(playerIndex).getText();
    }

    /**
     * Returns the color chosen in the given row. The first row is 0.
     */
    public PlayerColor getColorForPlayer(int playerIndex) {
        return (PlayerColor) colorBoxes.get(playerIndex).getSelectedItem();
    }

    public void addStartGameListener(ActionListener listener) {
        startGameButton.addActionListener(listener);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }

    /**
     * Returns the number of the avatar chosen in the given row. The first row is 0.
     */
    public int getAvatarForPlayer(int playerIndex) {
        return (Integer) avatarBoxes.get(playerIndex).getSelectedItem();
    }
}
