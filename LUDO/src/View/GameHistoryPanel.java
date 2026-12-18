package View;

import Model.DifficultyLevel;
import Model.GameRecord;
import Model.PlayerSummary;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Screen S6, the history of all finished games.
 *
 * Every saved game is one row with its date, level, the nicknames by place and the game time.
 * The history can only be read here, nothing can be edited or deleted, see FR HIST 2.
 * Before the first game the screen says that there are no games yet, see FR HIST 3.
 * A click on a column title sorts the games by that column, and a second click turns the order
 * around, see FR HIST 4.
 */
public class GameHistoryPanel extends JPanel {

    private static final String[] COLUMNS = {"Game", "Date", "Level", "1st place", "2nd place", "3rd place",
            "4th place", "Game time"};
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String TABLE_CARD = "table";
    private static final String EMPTY_CARD = "empty";

    // The history is read only, so no cell can be typed in
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        // The game number is a number, so 10 comes after 9 and not after 1
        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 ? Integer.class : String.class;
        }
    };
    private final JTable historyTable = new JTable(tableModel);
    // Shows the table, or the message for an empty history in its place
    private final CardLayout middleLayout = new CardLayout();
    private final JPanel middle = new JPanel(middleLayout);
    private final JLabel noteLabel = new JLabel(" ");
    private final JButton backButton = new JButton("Back");
    private final JComboBox<String> nicknameChoice = new JComboBox<>();
    private final JLabel summaryLabel = new JLabel(" ");

    public GameHistoryPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Game history");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 22f));
        JPanel playerArea = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        playerArea.add(new JLabel("Player"));
        playerArea.add(nicknameChoice);
        playerArea.add(summaryLabel);
        JPanel top = new JPanel(new BorderLayout());
        top.add(titleLabel, BorderLayout.WEST);
        top.add(playerArea, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        historyTable.setRowHeight(24);
        historyTable.getColumnModel().getColumn(0).setMaxWidth(60);
        historyTable.setRowSorter(createSorter());
        JLabel emptyLabel = new JLabel("No games yet. A game is saved here when it ends or when it is stopped.",
                JLabel.CENTER);
        emptyLabel.setFont(emptyLabel.getFont().deriveFont(18f));
        middle.add(new JScrollPane(historyTable), TABLE_CARD);
        middle.add(emptyLabel, EMPTY_CARD);
        add(middle, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(backButton);
        bottom.add(buttons, BorderLayout.WEST);
        bottom.add(noteLabel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    /**
     * Fills the table with games
     * The count of skipped rows is shown as a note for the admin's alert (if you see a lot of problamatic rows -> go check the DB or code)
     */
    public void showGames(List<GameRecord> games, int skippedRows) {
        tableModel.setRowCount(0);
        for (GameRecord game : games) {
            Object[] row = new Object[COLUMNS.length];
            row[0] = game.getGameId();
            row[1] = game.getEndTime().format(DATE_FORMAT);
            row[2] = game.getLevel().getDisplayName();
            for (int place = 0; place < 4; place++) {
                if (place < game.getRankedNicknames().size()) {
                    row[3 + place] = game.getRankedNicknames().get(place);
                } else {
                    row[3 + place] = "";
                }
            }
            row[7] = game.getDuration();
            tableModel.addRow(row);
        }
        middleLayout.show(middle, games.isEmpty() ? EMPTY_CARD : TABLE_CARD);
        if (skippedRows > 0) {
            noteLabel.setText("  Note, broken rows of the history file that could not be loaded, " + skippedRows + ".");
        } else {
            noteLabel.setText(" ");
        }
    }

    // Text would sort the dates by the day number and the levels by the alphabet, so these
    // columns get their own order. A game time of 100 hours or more has more digits, so the shorter
    // time comes first and two times of the same length sort right as text.
    private TableRowSorter<DefaultTableModel> createSorter() {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        Comparator<String> byDate = Comparator.comparing(text -> LocalDateTime.parse(text, DATE_FORMAT));
        Comparator<String> byLevel = Comparator.comparing(text -> DifficultyLevel.valueOf(text.toUpperCase(Locale.ROOT)));
        sorter.setComparator(1, byDate);
        sorter.setComparator(2, byLevel);
        sorter.setComparator(7, Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()));
        return sorter;
    }

    /**
     * Fills the list of nicknames to choose from. The summary stays empty until one is chosen.
     */
    public void showNicknames(List<String> nicknames) {
        nicknameChoice.removeAllItems();
        for (String nickname : nicknames) {
            nicknameChoice.addItem(nickname);
        }
        nicknameChoice.setSelectedIndex(-1);
        summaryLabel.setText(" ");
    }

    /**
     * The nickname chosen in the list, or null when none is chosen.
     */
    public String getChosenNickname() {
        return (String) nicknameChoice.getSelectedItem();
    }

    public void showSummary(PlayerSummary summary) {
        summaryLabel.setText(TextDirection.leftToRight(summary.getNickname() + " played " + summary.getGamesPlayed()
                + (summary.getGamesPlayed() == 1 ? " game" : " games") + ", won " + summary.getWins() + ", average place "
                + String.format(Locale.ROOT, "%.1f", summary.getAveragePlace())));
    }

    public void addNicknameChoiceListener(ActionListener listener) {
        nicknameChoice.addActionListener(listener);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }
}
