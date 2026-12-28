package View;

import Model.DifficultyLevel;
import Model.GameRecord;
import Model.GameStats;
import Model.PlayerSummary;
import Model.Texts;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
 * A second tab shows the statistics of the saved games, the games and wins of every nickname,
 * its share of wins and its best place, and above them the number of games, the average game
 * time and the games of every level. Its columns sort the same way, by a click on their title.
 */
public class GameHistoryPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String TABLE_CARD = "table";
    private static final String EMPTY_CARD = "empty";

    // The history is read only, so no cell can be typed in
    private final DefaultTableModel tableModel = new DefaultTableModel(columnTitles(), 0) {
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
    private final JButton backButton = new JButton(Texts.get("common.back"));
    private final JComboBox<String> nicknameChoice = new JComboBox<>();
    private final JLabel summaryLabel = new JLabel(" ");
    // The games are in the first tab and the statistics in the second
    private final JTabbedPane tabs = new JTabbedPane();
    // The statistics are read only too. The numbers are numbers, so a click on a title sorts them right.
    private final DefaultTableModel statsModel = new DefaultTableModel(statsColumnTitles(), 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 ? String.class : Integer.class;
        }
    };
    private final JTable statsTable = new JTable(statsModel);
    // Shows the statistics, or the message for an empty history in their place
    private final CardLayout statsLayout = new CardLayout();
    private final JPanel statsMiddle = new JPanel(statsLayout);
    private final JLabel overallLabel = new JLabel(" ");
    private final JLabel levelsLabel = new JLabel(" ");

    public GameHistoryPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(Texts.get("history.title"));
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 22f));
        JPanel playerArea = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        playerArea.add(new JLabel(Texts.get("history.player")));
        playerArea.add(nicknameChoice);
        playerArea.add(summaryLabel);
        JPanel top = new JPanel(new BorderLayout());
        top.add(titleLabel, BorderLayout.LINE_START);
        top.add(playerArea, BorderLayout.LINE_END);
        add(top, BorderLayout.NORTH);

        historyTable.setRowHeight(24);
        historyTable.getColumnModel().getColumn(0).setMaxWidth(60);
        historyTable.setRowSorter(createSorter());
        JLabel emptyLabel = new JLabel(Texts.get("history.empty"),
                JLabel.CENTER);
        emptyLabel.setFont(emptyLabel.getFont().deriveFont(18f));
        middle.add(new JScrollPane(historyTable), TABLE_CARD);
        middle.add(emptyLabel, EMPTY_CARD);
        tabs.addTab(Texts.get("history.gamesTab"), middle);
        tabs.addTab(Texts.get("history.statsTab"), createStatsTab());
        add(tabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEADING));
        buttons.add(backButton);
        bottom.add(buttons, BorderLayout.LINE_START);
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
            Object[] row = new Object[tableModel.getColumnCount()];
            row[0] = game.getGameId();
            row[1] = game.getEndTime().format(DATE_FORMAT);
            // The cell keeps the level itself, the table shows its name in the chosen language
            row[2] = game.getLevel();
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
            noteLabel.setText("  " + Texts.get("history.brokenRows", skippedRows));
        } else {
            noteLabel.setText(" ");
        }
    }

    // The statistics tab, the two lines of numbers of all the games above the table of the nicknames
    private JPanel createStatsTab() {
        JPanel numbers = new JPanel(new GridLayout(2, 1, 0, 4));
        numbers.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        overallLabel.setFont(overallLabel.getFont().deriveFont(Font.BOLD));
        numbers.add(overallLabel);
        numbers.add(levelsLabel);
        statsTable.setRowHeight(24);
        // The numbers stand in the middle of their cells, and the share of wins gets a percent sign
        DefaultTableCellRenderer middleNumber = new DefaultTableCellRenderer();
        middleNumber.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer percent = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : value + "%");
            }
        };
        percent.setHorizontalAlignment(SwingConstants.CENTER);
        for (int column = 1; column < statsModel.getColumnCount(); column++) {
            statsTable.getColumnModel().getColumn(column).setCellRenderer(column == 3 ? percent : middleNumber);
        }
        statsTable.setRowSorter(createStatsSorter());
        JLabel emptyLabel = new JLabel(Texts.get("stats.empty"), JLabel.CENTER);
        emptyLabel.setFont(emptyLabel.getFont().deriveFont(18f));
        JPanel tab = new JPanel(new BorderLayout());
        tab.add(numbers, BorderLayout.NORTH);
        tab.add(new JScrollPane(statsTable), BorderLayout.CENTER);
        statsMiddle.add(tab, TABLE_CARD);
        statsMiddle.add(emptyLabel, EMPTY_CARD);
        return statsMiddle;
    }

    /**
     * Fills the statistics tab with the numbers of the shown games.
     */
    public void showStatistics(GameStats stats) {
        statsModel.setRowCount(0);
        for (GameStats.PlayerStats player : stats.getPlayers()) {
            statsModel.addRow(new Object[] {player.getNickname(), player.getGamesPlayed(), player.getWins(),
                    player.getWinPercent(), player.getBestPlace()});
        }
        overallLabel.setText(Texts.get("stats.overall", stats.getGameCount(), stats.getAverageDuration()));
        // Every level is written with its name in the chosen language and its number of games
        StringBuilder levels = new StringBuilder();
        for (DifficultyLevel level : DifficultyLevel.values()) {
            if (levels.length() > 0) {
                levels.append("     ");
            }
            levels.append(Texts.get("stats.levelGames", level.getDisplayName(), stats.getGamesOn(level)));
        }
        levelsLabel.setText(levels.toString());
        statsLayout.show(statsMiddle, stats.getGameCount() == 0 ? EMPTY_CARD : TABLE_CARD);
    }

    // A click on a column title sorts the statistics by it, and a second click turns the order around.
    // The numbers sort as numbers by their column class, and the nicknames without caring about capital letters.
    private TableRowSorter<DefaultTableModel> createStatsSorter() {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(statsModel);
        sorter.setComparator(0, String.CASE_INSENSITIVE_ORDER);
        return sorter;
    }

    // The titles of the columns of the statistics in the chosen language
    private static String[] statsColumnTitles() {
        return new String[] {Texts.get("history.player"), Texts.get("stats.games"), Texts.get("stats.wins"),
                Texts.get("stats.winRate"), Texts.get("stats.bestPlace")};
    }

    // Text would sort the dates by the day number, so the date column gets its own order.
    // The level cell keeps the level itself, so the levels sort easy, medium, hard in every language. A game time of 100 hours or more has more digits, so the shorter
    // time comes first and two times of the same length sort right as text.
    private TableRowSorter<DefaultTableModel> createSorter() {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        Comparator<String> byDate = Comparator.comparing(text -> LocalDateTime.parse(text, DATE_FORMAT));
        Comparator<DifficultyLevel> byLevel = Comparator.naturalOrder();
        sorter.setComparator(1, byDate);
        sorter.setComparator(2, byLevel);
        sorter.setComparator(7, Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()));
        return sorter;
    }

    // The titles of the columns in the chosen language
    private static String[] columnTitles() {
        return new String[] {Texts.get("history.game"), Texts.get("history.date"), Texts.get("history.level"),
                Texts.get("results.place1"), Texts.get("results.place2"), Texts.get("results.place3"),
                Texts.get("results.place4"), Texts.get("history.time")};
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
        // English says game for one game and games for more, so there are two texts
        String key = summary.getGamesPlayed() == 1 ? "history.summaryOne" : "history.summaryMany";
        summaryLabel.setText(Texts.get(key, summary.getNickname(), summary.getGamesPlayed(), summary.getWins(),
                String.format(Locale.ROOT, "%.1f", summary.getAveragePlace())));
    }

    public void addNicknameChoiceListener(ActionListener listener) {
        nicknameChoice.addActionListener(listener);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }
}
