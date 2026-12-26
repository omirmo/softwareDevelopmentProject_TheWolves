package View;

import Model.Question;
import Model.Texts;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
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

    // The cells of the table cannot be typed in, every change goes through the question window
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[] {Texts.get("qm.id"), Texts.get("qm.level"),
            Texts.get("qm.question"), Texts.get("qm.correct")}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable questionTable = new JTable(tableModel);
    private final JLabel countLabel = new JLabel(" ");
    private final JButton addButton = new JButton(Texts.get("qm.add"));
    private final JButton editButton = new JButton(Texts.get("qm.edit"));
    private final JButton deleteButton = new JButton(Texts.get("qm.delete"));
    private final JButton backButton = new JButton(Texts.get("qm.logOut"));

    public QuestionManagementPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(Texts.get("qm.title"));
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 22f));
        JPanel top = new JPanel(new BorderLayout());
        top.add(titleLabel, BorderLayout.LINE_START);
        top.add(countLabel, BorderLayout.LINE_END);
        add(top, BorderLayout.NORTH);

        // One question at a time can be chosen for Edit or Delete
        questionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        questionTable.setRowHeight(24);
        questionTable.getColumnModel().getColumn(0).setMaxWidth(50);
        questionTable.getColumnModel().getColumn(1).setMaxWidth(80);
        questionTable.getColumnModel().getColumn(2).setPreferredWidth(600);
        questionTable.getColumnModel().getColumn(3).setPreferredWidth(250);
        add(new JScrollPane(questionTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 0));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(backButton);
        add(buttons, BorderLayout.SOUTH);
    }

    /**
     * Fills the table with these questions, one row each.
     */
    public void showQuestions(List<Question> questions) {
        tableModel.setRowCount(0);
        for (Question question : questions) {
            tableModel.addRow(new Object[] {question.getId(), question.getDifficulty().getDisplayName(),
                    question.getText(), question.getCorrectOption()});
        }
        countLabel.setText(Texts.get("qm.count", questions.size()));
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
