package View;

import Model.DifficultyLevel;
import Model.GameSession;
import Model.Player;
import Model.PlayerColor;
import Model.Texts;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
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

    // The width of the content of the card, and of the parts of one player row
    private static final int CONTENT_WIDTH = 690;
    private static final int LABEL_WIDTH = 92;
    private static final int NICKNAME_WIDTH = 240;
    private static final int COLOR_WIDTH = 142;
    private static final int AVATAR_WIDTH = 192;
    private static final int ROW_HEIGHT = 40;
    private static final int GAP = 12;

    // We read the allowed range and the levels from the model so the screen and the rules never disagree
    private final SegmentedChoice<Integer> playerCountChoice = new SegmentedChoice<>(allowedPlayerCounts());
    private final SegmentedChoice<DifficultyLevel> difficultyLevelChoice =
            new SegmentedChoice<>(List.of(DifficultyLevel.values()));
    private final List<JLabel> playerRowLabels = new ArrayList<>();
    private final List<JTextField> nicknameFields = new ArrayList<>();
    // One avatar list in every row, after the color
    private final List<JComboBox<Integer>> avatarBoxes = new ArrayList<>();
    private final List<JComboBox<PlayerColor>> colorBoxes = new ArrayList<>();
    private final JButton startGameButton = ButtonLook.style(new JButton(Texts.get("setup.start")),
            ButtonLook.Kind.IMPORTANT, LineIcon.Sign.PLAY);
    private final JButton backButton = ButtonLook.style(new JButton(Texts.get("common.back")),
            ButtonLook.Kind.NORMAL, LineIcon.Sign.BACK);

    public GameSetupPanel() {
        super(new BorderLayout());
        setBorder(new Padding(10, 20, 8, 20));
        add(new ScreenHeader(Texts.get("setup.title")), BorderLayout.NORTH);
        add(createCardArea(), BorderLayout.CENTER);

        // Whenever the player count changes we turn the matching rows on or off
        playerCountChoice.addChoiceListener(this::updatePlayerRowsForSelectedCount);
        updatePlayerRowsForSelectedCount();
    }

    private static List<Integer> allowedPlayerCounts() {
        List<Integer> counts = new ArrayList<>();
        for (int count = GameSession.MIN_PLAYERS; count <= GameSession.MAX_PLAYERS; count++) {
            counts.add(count);
        }
        return counts;
    }

    // The card stands in the middle. In a small window with the largest text it can be scrolled.
    private JScrollPane createCardArea() {
        CardPanel card = new CardPanel(new BorderLayout(), 20);
        card.add(createForm());
        // GridBagLayout with a single child keeps that child centered
        JPanel middle = new JPanel(new GridBagLayout());
        middle.add(card);
        // The background of the game shows around the card
        return new ClearScroll(middle, true);
    }

    // Puts all the parts of the card under each other
    private JPanel createForm() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints line = new GridBagConstraints();
        line.gridx = 0;
        line.fill = GridBagConstraints.HORIZONTAL;
        line.weightx = 1;
        form.add(createTopChoices(), line);
        form.add(withSpace(new NoteText(Texts.get("setup.levelNote"), Shade.MUTED, CONTENT_WIDTH), 8, 10), line);
        form.add(CardPanel.newLine(), line);
        form.add(withSpace(createPlayerRows(), 10, 0), line);
        form.add(withSpace(new NoteText(Texts.get("setup.nicknameRule", Player.MAX_NICKNAME_LENGTH), Shade.MUTED,
                CONTENT_WIDTH), 8, 10), line);
        form.add(CardPanel.newLine(), line);
        form.add(withSpace(createButtonArea(), 12, 0), line);
        return form;
    }

    // The number of players and the level next to each other, each with its name above it
    private JPanel createTopChoices() {
        JPanel choices = new JPanel(new GridBagLayout());
        GridBagConstraints place = new GridBagConstraints();
        place.fill = GridBagConstraints.HORIZONTAL;
        place.gridy = 0;
        place.weightx = 0.38;
        choices.add(boldLabel(Texts.get("setup.playerCount")), place);
        place.gridx = 2;
        place.weightx = 0.62;
        choices.add(boldLabel(Texts.get("setup.level")), place);
        place.gridy = 1;
        place.gridx = 0;
        place.weightx = 0.38;
        choices.add(withSpace(playerCountChoice, 6, 0), place);
        place.gridx = 1;
        place.weightx = 0;
        choices.add(Box.createHorizontalStrut(28), place);
        place.gridx = 2;
        place.weightx = 0.62;
        choices.add(withSpace(difficultyLevelChoice, 6, 0), place);
        return choices;
    }

    // We always build rows for the largest number of players and just turn off the extra ones.
    // That is simpler than adding and removing rows every time the count changes.
    private JPanel createPlayerRows() {
        JPanel rows = new JPanel();
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        PlayerColor[] allColors = PlayerColor.values();
        for (int playerIndex = 0; playerIndex < GameSession.MAX_PLAYERS; playerIndex++) {
            JLabel rowLabel = boldLabel(Texts.get("setup.player", playerIndex + 1));
            JTextField nicknameField = new JTextField();
            JComboBox<PlayerColor> colorBox = new JComboBox<>(allColors);
            colorBox.setRenderer(new ColorRenderer());
            // Each row starts with a different color, so the default colors are already valid
            colorBox.setSelectedIndex(playerIndex % allColors.length);
            // Each row also starts with a different avatar, so every player has one without choosing
            JComboBox<Integer> avatarBox = Avatars.newChoiceBox(Avatars.defaultFor(playerIndex));

            // The fields have no words of their own, so a screen reader gets the name of their row
            nicknameField.getAccessibleContext().setAccessibleName(rowLabel.getText());
            colorBox.getAccessibleContext().setAccessibleName(rowLabel.getText());
            avatarBox.getAccessibleContext().setAccessibleName(Texts.get("look.avatar"));

            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
            row.add(sized(rowLabel, LABEL_WIDTH));
            row.add(sized(nicknameField, NICKNAME_WIDTH));
            row.add(Box.createHorizontalStrut(GAP));
            row.add(sized(colorBox, COLOR_WIDTH));
            row.add(Box.createHorizontalStrut(GAP));
            row.add(sized(avatarBox, AVATAR_WIDTH));
            rows.add(row);
            rows.add(Box.createVerticalStrut(6));

            playerRowLabels.add(rowLabel);
            nicknameFields.add(nicknameField);
            colorBoxes.add(colorBox);
            avatarBoxes.add(avatarBox);
        }
        return rows;
    }

    // Gives a part of a player row its width, so the parts of all the rows stand exactly under each other
    private static JComponent sized(JComponent part, int width) {
        part.setPreferredSize(new Dimension(width, ROW_HEIGHT));
        return part;
    }

    private static JLabel boldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        return label;
    }

    // Leaves an empty space above and under a part of the card
    private static JPanel withSpace(JComponent part, int above, int under) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBorder(new Padding(above, 0, under, 0));
        holder.add(part);
        return holder;
    }

    // Back stands at the start of the line and Start game at its end
    private JPanel createButtonArea() {
        JPanel buttonArea = new JPanel(new BorderLayout());
        buttonArea.add(backButton, BorderLayout.LINE_START);
        buttonArea.add(startGameButton, BorderLayout.LINE_END);
        return buttonArea;
    }

    /**
     * Shows every color of the list with a dot in this color before its name.
     */
    private static final class ColorRenderer extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                boolean cellHasFocus) {
            JLabel line = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof PlayerColor) {
                ColorDot dot = new ColorDot((PlayerColor) value, 11);
                line.setIcon(dot);
                line.setDisabledIcon(dot);
                line.setIconTextGap(UiScale.px(8));
            }
            return line;
        }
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
        return playerCountChoice.getSelected();
    }

    public DifficultyLevel getSelectedDifficultyLevel() {
        return difficultyLevelChoice.getSelected();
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
