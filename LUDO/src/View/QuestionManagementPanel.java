package View;

import Model.Question;
import Model.Texts;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Screen S8, the list of all the questions in the question database.
 *
 * Only the administrator reaches this screen, after the login. The table shows the id, the level,
 * the question and its correct answer. The buttons add a question, edit or delete the chosen one,
 * and Log Out goes back to the menu, see FR ADMIN 2 and FR ADMIN 8.
 */
public class QuestionManagementPanel extends JPanel {

    private static final int QUESTION_COLUMN = 2;
    private static final int ANSWER_COLUMN = 3;

    // The cells of the table cannot be typed in, every change goes through the question window
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[] {Texts.get("qm.id"), Texts.get("qm.level"),
            Texts.get("qm.question"), Texts.get("qm.correct")}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    // The question and its answer can be long, so they go on in the next line
    private final DesignTable questionTable = new DesignTable(tableModel, 32, QUESTION_COLUMN, ANSWER_COLUMN);
    private final JScrollPane scroller = new ClearScroll(questionTable, false);
    private final JLabel countLabel = new JLabel(" ");
    // Says which of the questions are in sight right now
    private final JLabel rangeLabel = new ShadeLabel(" ", Shade.MUTED);
    private final JButton addButton = ButtonLook.style(new JButton(Texts.get("qm.add")),
            ButtonLook.Kind.IMPORTANT, LineIcon.Sign.PLUS);
    private final JButton editButton = ButtonLook.style(new JButton(Texts.get("qm.edit")),
            ButtonLook.Kind.NORMAL, LineIcon.Sign.PENCIL);
    private final JButton deleteButton = ButtonLook.style(new JButton(Texts.get("qm.delete")),
            ButtonLook.Kind.DANGER, LineIcon.Sign.TRASH);
    private final JButton backButton = ButtonLook.style(new JButton(Texts.get("qm.logOut")),
            ButtonLook.Kind.NORMAL, LineIcon.Sign.EXIT);

    public QuestionManagementPanel() {
        super(new BorderLayout());
        setBorder(new Padding(10, 20, 8, 20));
        countLabel.setFont(countLabel.getFont().deriveFont(Font.BOLD, 14f));
        add(new ScreenHeader(Texts.get("qm.title"), countLabel), BorderLayout.NORTH);

        // One question at a time can be chosen for Edit or Delete
        questionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        questionTable.setNarrowColumns(0, 1);
        questionTable.getColumnModel().getColumn(QUESTION_COLUMN).setPreferredWidth(500);
        questionTable.getColumnModel().getColumn(ANSWER_COLUMN).setPreferredWidth(330);
        // Every move of the table, and every new height of a row, can bring other questions into sight
        scroller.getViewport().addChangeListener(event -> showRange());

        CardPanel card = new CardPanel(new BorderLayout(), 16);
        card.add(scroller, BorderLayout.CENTER);
        card.add(createBottom(), BorderLayout.SOUTH);
        JPanel middle = new JPanel(new BorderLayout());
        middle.setBorder(new Padding(0, 30, 0, 30));
        middle.add(card);
        add(middle, BorderLayout.CENTER);
    }

    // The buttons that change the bank at the start of the line, and Log Out at its end
    private JPanel createBottom() {
        JPanel changes = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        for (JButton button : new JButton[] {addButton, editButton, deleteButton}) {
            changes.add(button);
            changes.add(Box.createHorizontalStrut(8));
        }
        JPanel end = new JPanel(new BorderLayout());
        rangeLabel.setBorder(new Padding(0, 10, 0, 10));
        end.add(rangeLabel, BorderLayout.CENTER);
        end.add(backButton, BorderLayout.LINE_END);
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setBorder(new Padding(10, 0, 0, 0));
        buttons.add(changes, BorderLayout.LINE_START);
        buttons.add(end, BorderLayout.LINE_END);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(CardPanel.newLine(), BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);
        return bottom;
    }

    // Finds the first and the last question in sight and writes them, for example 1 to 9 of 57
    private void showRange() {
        Rectangle inSight = scroller.getViewport().getViewRect();
        int count = questionTable.getRowCount();
        if (count == 0 || inSight.height == 0) {
            rangeLabel.setText(" ");
            return;
        }
        int first = questionTable.rowAtPoint(new Point(0, inSight.y));
        int last = questionTable.rowAtPoint(new Point(0, inSight.y + inSight.height - 1));
        // A place under the last row belongs to no row
        rangeLabel.setText(Texts.get("qm.range", Math.max(first, 0) + 1, last < 0 ? count : last + 1, count));
    }

    /**
     * Fills the table with these questions, one row each.
     */
    public void showQuestions(List<Question> questions) {
        tableModel.setRowCount(0);
        for (Question question : questions) {
            tableModel.addRow(new Object[] {question.getId(), question.getDifficulty(),
                    question.getText(), question.getCorrectOption()});
        }
        countLabel.setText(Texts.get("qm.count", questions.size()));
        showRange();
    }

    /**
     * The id of the question chosen in the table, or minus 1 when no row is chosen.
     */
    public int getSelectedQuestionId() {
        int row = questionTable.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    public void addAddQuestionListener(ActionListener listener) {
        addButton.addActionListener(listener);
    }

    public void addEditQuestionListener(ActionListener listener) {
        editButton.addActionListener(listener);
    }

    public void addDeleteQuestionListener(ActionListener listener) {
        deleteButton.addActionListener(listener);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }
}
