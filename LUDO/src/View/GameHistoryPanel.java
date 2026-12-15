package View;

import Model.GameRecord;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Screen S6, the history of all finished games, see FR HIST 1.
 *
 * Every saved game is one row with its date, level, the nicknames by place and the game time.
 * The history can only be read here, nothing can be edited or deleted, see FR HIST 2.
 * Before the first game the screen says that there are no games yet, see FR HIST 3.
 */
public class GameHistoryPanel extends JPanel {
    private static final String[] COLUMNS = {"Game", "Date", "Level", "1st place", "2nd place", "3rd place", "4th place", "Game time"};
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String TABLE_CARD = "table";
    private static final String EMPTY_CARD = "empty";

    // The history is read only, so no cell can be typed in
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable historyTable = new JTable(tableModel);
    // Shows the table, or the message for an empty history in its place
    private final CardLayout middleLayout = new CardLayout();
    private final JPanel middle = new JPanel(middleLayout);
    private final JLabel noteLabel = new JLabel(" ");
    private final JButton backButton = new JButton("Back");

    public GameHistoryPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Game history");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 22f));
        add(titleLabel, BorderLayout.NORTH);

        historyTable.setRowHeight(24);
        historyTable.getColumnModel().getColumn(0).setMaxWidth(60);
        JLabel emptyLabel = new JLabel("No games yet. A game is saved here when it is played to the end.",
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
}
