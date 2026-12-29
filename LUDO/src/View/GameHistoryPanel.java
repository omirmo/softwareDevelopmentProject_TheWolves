package View;

import Model.DifficultyLevel;
import Model.GameRecord;
import Model.GameStats;
import Model.PlayerSummary;
import Model.Texts;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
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
    // The nicknames start in this column, one column for each of the four places
    private static final int FIRST_PLACE_COLUMN = 3;
    private static final int PLACES = 4;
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
    private final DesignTable historyTable = new DesignTable(tableModel, 38);
    // Shows the table, or the message for an empty history in its place
    private final CardLayout middleLayout = new CardLayout();
    private final JPanel middle = new JPanel(middleLayout);
    private final JLabel noteLabel = new ShadeLabel(" ", Shade.DANGER);
    // How many games the table shows now
    private final JLabel countLabel = new ShadeLabel(" ", Shade.MUTED);
    private final JButton backButton = ButtonLook.style(new JButton(Texts.get("common.back")),
            ButtonLook.Kind.NORMAL, LineIcon.Sign.BACK);
    private final JComboBox<String> nicknameChoice = new JComboBox<>();
    private final JLabel summaryLabel = new ShadeLabel(" ", Shade.TEXT);
    // The order of the rows, and which of them are shown
    private final TableRowSorter<DefaultTableModel> sorter = createSorter();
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
    private final DesignTable statsTable = new DesignTable(statsModel, 38);
    // Shows the statistics, or the message for an empty history in their place
    private final CardLayout statsLayout = new CardLayout();
    private final JPanel statsMiddle = new JPanel(statsLayout);
    private final JLabel overallLabel = new JLabel(" ");
    private final JLabel levelsLabel = new ShadeLabel(" ", Shade.MUTED);

    public GameHistoryPanel() {
        super(new BorderLayout());
        setBorder(new Padding(10, 20, 8, 20));
        JLabel playerLabel = new JLabel(Texts.get("history.player"));
        playerLabel.setFont(playerLabel.getFont().deriveFont(Font.BOLD, 14f));
        playerLabel.setLabelFor(nicknameChoice);
        nicknameChoice.setPreferredSize(new Dimension(160, 38));
        nicknameChoice.addActionListener(event -> showGamesOfChosenPlayer());
        add(new ScreenHeader(Texts.get("history.title"), playerLabel, nicknameChoice), BorderLayout.NORTH);

        historyTable.setNarrowColumns(0);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        // The winner of every game stands out
        historyTable.setGoldColumn(FIRST_PLACE_COLUMN);
        historyTable.setRowSorter(sorter);
        middle.add(new ClearScroll(historyTable, true), TABLE_CARD);
        middle.add(emptyMessage("history.empty"), EMPTY_CARD);
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 14f));
        tabs.addTab(Texts.get("history.gamesTab"), new LineIcon(LineIcon.Sign.CALENDAR, 16), middle);
        tabs.addTab(Texts.get("history.statsTab"), new LineIcon(LineIcon.Sign.STAR, 16), createStatsTab());

        CardPanel card = new CardPanel(new BorderLayout(), 16);
        card.add(tabs, BorderLayout.CENTER);
        card.add(createBottom(), BorderLayout.SOUTH);
        JPanel cardPlace = new JPanel(new BorderLayout());
        cardPlace.setBorder(new Padding(0, 30, 0, 30));
        cardPlace.add(card);
        add(cardPlace, BorderLayout.CENTER);
    }

    // The message in the place of an empty table
    private static JLabel emptyMessage(String textKey) {
        JLabel message = new ShadeLabel(Texts.get(textKey), Shade.MUTED);
        message.setHorizontalAlignment(SwingConstants.CENTER);
        message.setFont(message.getFont().deriveFont(16f));
        return message;
    }

    // Back at the start of the line, the summary of a chosen player in the middle and the count at the end
    private JPanel createBottom() {
        JPanel texts = new JPanel(new BorderLayout());
        summaryLabel.setHorizontalAlignment(SwingConstants.CENTER);
        noteLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // The note about broken rows takes a place only when there is one
        noteLabel.setVisible(false);
        texts.add(summaryLabel, BorderLayout.CENTER);
        texts.add(noteLabel, BorderLayout.SOUTH);
        JPanel line = new JPanel(new BorderLayout());
        line.setBorder(new Padding(10, 0, 0, 0));
        line.add(backButton, BorderLayout.LINE_START);
        line.add(texts, BorderLayout.CENTER);
        line.add(countLabel, BorderLayout.LINE_END);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(CardPanel.newLine(), BorderLayout.NORTH);
        bottom.add(line, BorderLayout.CENTER);
        return bottom;
    }

    // Shows only the games in which the chosen player took part, or all of them again
    private void showGamesOfChosenPlayer() {
        String nickname = getChosenNickname();
        if (nickname == null) {
            sorter.setRowFilter(null);
            summaryLabel.setText(" ");
        } else {
            sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> row) {
                    for (int place = 0; place < PLACES; place++) {
                        // Dana and dana are the same player, like in the statistics
                        if (nickname.equalsIgnoreCase(row.getStringValue(FIRST_PLACE_COLUMN + place))) {
                            return true;
                        }
                    }
                    return false;
                }
            });
        }
        showCount();
    }

    // English says game for one game and games for more, so there are two texts
    private void showCount() {
        int count = historyTable.getRowCount();
        countLabel.setText(Texts.get(count == 1 ? "history.countOne" : "history.countMany", count));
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
            for (int place = 0; place < PLACES; place++) {
                if (place < game.getRankedNicknames().size()) {
                    row[FIRST_PLACE_COLUMN + place] = game.getRankedNicknames().get(place);
                } else {
                    row[FIRST_PLACE_COLUMN + place] = "";
                }
            }
            row[7] = game.getDuration();
            tableModel.addRow(row);
        }
        middleLayout.show(middle, games.isEmpty() ? EMPTY_CARD : TABLE_CARD);
        noteLabel.setVisible(skippedRows > 0);
        noteLabel.setText(skippedRows > 0 ? Texts.get("history.brokenRows", skippedRows) : " ");
        showCount();
    }

    // The statistics tab, the two lines of numbers of all the games above the table of the nicknames
    private JPanel createStatsTab() {
        JPanel numbers = new JPanel(new GridLayout(2, 1, 0, 4));
        numbers.setBorder(new Padding(4, 10, 8, 10));
        overallLabel.setFont(overallLabel.getFont().deriveFont(Font.BOLD));
        numbers.add(overallLabel);
        numbers.add(levelsLabel);
        // The numbers stand in the middle of their cells, and the share of wins gets a percent sign
        DefaultTableCellRenderer middleNumber = new DesignTable.PlainCell();
        middleNumber.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer percent = new DesignTable.PlainCell() {
            private static final long serialVersionUID = 1L;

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
        JPanel tab = new JPanel(new BorderLayout());
        tab.add(numbers, BorderLayout.NORTH);
        tab.add(new ClearScroll(statsTable, true), BorderLayout.CENTER);
        statsMiddle.add(tab, TABLE_CARD);
        statsMiddle.add(emptyMessage("stats.empty"), EMPTY_CARD);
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
        TableRowSorter<DefaultTableModel> gameSorter = new TableRowSorter<>(tableModel);
        Comparator<String> byDate = Comparator.comparing(text -> LocalDateTime.parse(text, DATE_FORMAT));
        Comparator<DifficultyLevel> byLevel = Comparator.naturalOrder();
        gameSorter.setComparator(1, byDate);
        gameSorter.setComparator(2, byLevel);
        gameSorter.setComparator(7, Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()));
        return gameSorter;
    }

    // The titles of the columns in the chosen language
    private static String[] columnTitles() {
        return new String[] {Texts.get("history.game"), Texts.get("history.date"), Texts.get("history.level"),
                Texts.get("results.place1"), Texts.get("results.place2"), Texts.get("results.place3"),
                Texts.get("results.place4"), Texts.get("history.time")};
    }

    /**
     * Fills the list of nicknames to choose from. The first line of the list is all the players, so
     * the table starts with all the games, and the summary stays empty until a nickname is chosen.
     */
    public void showNicknames(List<String> nicknames) {
        nicknameChoice.removeAllItems();
        nicknameChoice.addItem(Texts.get("history.allPlayers"));
        for (String nickname : nicknames) {
            nicknameChoice.addItem(nickname);
        }
        nicknameChoice.setSelectedIndex(0);
    }

    /**
     * The nickname chosen in the list, or null when all the players are chosen.
     */
    public String getChosenNickname() {
        // The place in the list decides and not the text, because a player can have any nickname
        return nicknameChoice.getSelectedIndex() <= 0 ? null : (String) nicknameChoice.getSelectedItem();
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
