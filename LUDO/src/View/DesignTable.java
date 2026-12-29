package View;

import Model.DifficultyLevel;
import Model.QuestionDifficulty;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.text.Bidi;

/**
 * A table like in our design. Its title line is a soft box, thin lines separate the rows, a level is
 * shown as a small colored badge, and the chosen row is light blue with a blue bar at its start.
 *
 * Columns with long texts can go on in the next line, and then their rows get higher. All the
 * colors are asked at every paint, so the table follows a change between light and dark at once.
 */
public class DesignTable extends JTable {

    private static final long serialVersionUID = 1L;

    // The empty space at both sides of a cell, and above and under a text of a few lines
    private static final int SIDE_SPACE = 10;
    private static final int LINE_SPACE = 6;
    // The place of the small triangle next to the title of a sorted column
    private static final int TRIANGLE_SPACE = 14;
    // A cell without a value shows this dash, for example the fourth place in a game of two
    private static final String NO_VALUE = "\u2014";

    // The column whose title is gold, like the first place. Minus one means no column.
    private int goldColumn = -1;
    // The columns whose texts go on in the next line, true at the index of such a column
    private final boolean[] longTextColumns;
    // The columns that are only as wide as their values, true at the index of such a column
    private final boolean[] narrowColumns;
    private final transient LongTextCell longTextCell = new LongTextCell();

    /**
     * Makes a table with rows of this height. The last numbers are the columns with long texts.
     */
    public DesignTable(TableModel model, int rowHeight, int... columnsWithLongTexts) {
        super(model);
        longTextColumns = new boolean[model.getColumnCount()];
        narrowColumns = new boolean[model.getColumnCount()];
        for (int column : columnsWithLongTexts) {
            longTextColumns[column] = true;
        }
        setOpaque(false);
        setRowHeight(rowHeight);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setIntercellSpacing(new Dimension(0, 1));
        setFillsViewportHeight(false);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setOpaque(false);
        getTableHeader().setFont(getTableHeader().getFont().deriveFont(Font.BOLD, 13f));
        getTableHeader().setDefaultRenderer(new TitleCell());
        getColumnModel().setColumnMargin(0);
    }

    /**
     * Writes the title of this column in gold and its values in strong letters.
     */
    public void setGoldColumn(int column) {
        goldColumn = column;
    }

    /**
     * Keeps these columns only as wide as their values, like a number, so the others get more place.
     */
    public void setNarrowColumns(int... columns) {
        for (int column : columns) {
            narrowColumns[column] = true;
        }
    }

    // The lines between the rows are as quiet as the other lines of a card
    @Override
    public Color getGridColor() {
        return Shade.CARD_BORDER.get();
    }

    @Override
    public TableCellRenderer getCellRenderer(int row, int column) {
        int modelColumn = convertColumnIndexToModel(column);
        // The constructor of JTable asks before the list of the long columns is made
        if (longTextColumns != null && longTextColumns[modelColumn]) {
            return longTextCell;
        }
        TableCellRenderer ownRenderer = getColumnModel().getColumn(column).getCellRenderer();
        return ownRenderer != null ? ownRenderer : new PlainCell();
    }

    // In a narrow window the table stays as wide as its values need, and then it moves to the sides
    @Override
    public boolean getScrollableTracksViewportWidth() {
        return getParent() == null || getParent().getWidth() >= getMinimumSize().width;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(getMinimumSize().width, super.getPreferredSize().height);
    }

    // The width of the columns decides how many lines a text needs, so the heights are found after the layout
    @Override
    public void doLayout() {
        fitColumnWidths();
        super.doLayout();
        fitRowHeights();
    }

    // No column gets smaller than its title and its values, so a date or a time is never cut
    void fitColumnWidths() {
        for (int column = 0; column < getColumnCount(); column++) {
            int modelColumn = convertColumnIndexToModel(column);
            TableColumn place = getColumnModel().getColumn(column);
            int width = getTableHeader().getDefaultRenderer().getTableCellRendererComponent(this,
                    place.getHeaderValue(), false, false, -1, column).getPreferredSize().width + UiScale.px(TRIANGLE_SPACE);
            for (int row = 0; row < getRowCount() && !longTextColumns[modelColumn]; row++) {
                width = Math.max(width, prepareRenderer(getCellRenderer(row, column), row, column)
                        .getPreferredSize().width);
            }
            // A new width asks for a new layout, so it is set only when it really changes
            if (place.getMinWidth() != width) {
                place.setMaxWidth(Integer.MAX_VALUE);
                place.setMinWidth(width);
            }
            if (narrowColumns[modelColumn] && place.getMaxWidth() != width) {
                place.setMaxWidth(width);
            }
        }
    }

    // Makes every row as high as its longest text needs, and never lower than a normal row
    void fitRowHeights() {
        for (int row = 0; row < getRowCount(); row++) {
            int height = getRowHeight();
            for (int column = 0; column < getColumnCount(); column++) {
                if (longTextColumns[convertColumnIndexToModel(column)]) {
                    height = Math.max(height, longTextCell.heightOf(this, row, column));
                }
            }
            // Setting a height asks for a new layout, so it happens only when the height really changes
            if (getRowHeight(row) != height) {
                setRowHeight(row, height);
            }
        }
    }

    // The background of a chosen row, and the blue bar at its start
    private static void paintChosen(Graphics graphics, Component cell, boolean chosen, boolean firstColumn) {
        if (!chosen) {
            return;
        }
        graphics.setColor(Shade.CHOSEN_ROW.get());
        graphics.fillRect(0, 0, cell.getWidth(), cell.getHeight());
        if (firstColumn) {
            int bar = UiScale.px(3);
            graphics.setColor(Shade.ACCENT_TEXT.get());
            boolean fromLeft = cell.getComponentOrientation().isLeftToRight();
            graphics.fillRect(fromLeft ? 0 : cell.getWidth() - bar, 0, bar, cell.getHeight());
        }
    }

    /**
     * A cell with a short text, a number or a level.
     */
    static class PlainCell extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        private boolean chosen;
        private boolean firstColumn;
        // The level of the cell and its colors, null when the cell has no level
        private transient QuestionDifficulty badge;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            chosen = isSelected;
            firstColumn = column == 0;
            badge = badgeOf(value);
            boolean gold = table instanceof DesignTable
                    && ((DesignTable) table).goldColumn == table.convertColumnIndexToModel(column);
            setFont(table.getFont().deriveFont(gold || badge != null ? Font.BOLD : Font.PLAIN));
            // The number at the start of a row is only its name, so it is quieter than the values
            setForeground(column == 0 && value instanceof Number ? Shade.MUTED.get() : Shade.TEXT.get());
            setBorder(new Padding(0, SIDE_SPACE, 0, SIDE_SPACE));
            setComponentOrientation(table.getComponentOrientation());
            setOpaque(false);
            if (value == null || "".equals(value)) {
                setText(NO_VALUE);
                setForeground(Shade.MUTED.get());
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            paintChosen(graphics, this, chosen, firstColumn);
            if (badge == null) {
                super.paintComponent(graphics);
                return;
            }
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            FontMetrics metrics = pen.getFontMetrics(getFont());
            int side = UiScale.px(SIDE_SPACE);
            int width = metrics.stringWidth(getText()) + 2 * side;
            int height = metrics.getHeight() + UiScale.px(4);
            int x = getComponentOrientation().isLeftToRight() ? side / 2 : getWidth() - side / 2 - width;
            int y = (getHeight() - height) / 2;
            pen.setColor(ColorPalette.lightColorFor(badge));
            pen.fill(new RoundRectangle2D.Double(x, y, width, height, height, height));
            pen.setColor(ColorPalette.darkColorFor(badge));
            pen.setFont(getFont());
            pen.drawString(getText(), x + side, y + (height - metrics.getHeight()) / 2 + metrics.getAscent());
            pen.dispose();
        }

        // A badge has a round end on both sides of its text, so it is wider than the text
        @Override
        public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            return badge == null ? size : new Dimension(size.width + UiScale.px(SIDE_SPACE), size.height);
        }

        // The levels of a game have the same names and the same colors as the levels of a question
        private static QuestionDifficulty badgeOf(Object value) {
            if (value instanceof QuestionDifficulty) {
                return (QuestionDifficulty) value;
            }
            if (value instanceof DifficultyLevel) {
                return QuestionDifficulty.valueOf(((DifficultyLevel) value).name());
            }
            return null;
        }
    }

    /**
     * A cell with a long text that goes on in the next line.
     */
    private static final class LongTextCell extends JTextArea implements TableCellRenderer {

        private static final long serialVersionUID = 1L;

        private boolean chosen;
        private boolean firstColumn;

        LongTextCell() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            prepare(table, value, row, column);
            chosen = isSelected;
            firstColumn = column == 0;
            // Only the column before the last one is in the strong color, so the question stands out
            setForeground(column == table.getColumnCount() - 1 ? Shade.MUTED.get() : Shade.TEXT.get());
            return this;
        }

        private void prepare(JTable table, Object value, int row, int column) {
            String text = String.valueOf(value);
            setFont(table.getFont());
            setText(text);
            setComponentOrientation(hasRightToLeftLetters(text) ? ComponentOrientation.RIGHT_TO_LEFT
                    : ComponentOrientation.LEFT_TO_RIGHT);
            int width = table.getColumnModel().getColumn(column).getWidth();
            setBorder(new Padding(LINE_SPACE, SIDE_SPACE, LINE_SPACE, SIDE_SPACE));
            setSize(width, Short.MAX_VALUE);
            // A short text stands in the middle of a row that is high because of another text
            int free = table.getRowHeight(row) - 1 - getPreferredSize().height;
            if (free > 0) {
                int normal = Math.round(free / 2f / UiScale.getCurrentFactor());
                setBorder(new Padding(LINE_SPACE + normal, SIDE_SPACE, LINE_SPACE, SIDE_SPACE));
            }
        }

        int heightOf(JTable table, int row, int column) {
            setFont(table.getFont());
            setText(String.valueOf(table.getValueAt(row, column)));
            setBorder(new Padding(LINE_SPACE, SIDE_SPACE, LINE_SPACE, SIDE_SPACE));
            setSize(table.getColumnModel().getColumn(column).getWidth(), Short.MAX_VALUE);
            return getPreferredSize().height + 1;
        }

        // The questions are written in English, and a question in Hebrew or Arabic starts on the right
        private static boolean hasRightToLeftLetters(String text) {
            return !text.isEmpty() && Bidi.requiresBidi(text.toCharArray(), 0, text.length());
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            paintChosen(graphics, this, chosen, firstColumn);
            super.paintComponent(graphics);
        }
    }

    /**
     * The title of a column. A small triangle shows how the rows are sorted by this column.
     */
    private static final class TitleCell extends JLabel implements TableCellRenderer {

        private static final long serialVersionUID = 1L;
        private static final int TITLE_HEIGHT = 34;

        private boolean firstColumn;
        private boolean lastColumn;
        private transient SortOrder order;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            int modelColumn = table.convertColumnIndexToModel(column);
            setText(String.valueOf(value));
            setFont(table.getTableHeader().getFont());
            // A title stands like the values under it, at the start of the column or in its middle
            TableCellRenderer cell = table.getColumnModel().getColumn(column).getCellRenderer();
            setHorizontalAlignment(cell instanceof JLabel ? ((JLabel) cell).getHorizontalAlignment()
                    : SwingConstants.LEADING);
            setComponentOrientation(table.getComponentOrientation());
            setBorder(new Padding(0, SIDE_SPACE, 0, SIDE_SPACE));
            setForeground(((DesignTable) table).goldColumn == modelColumn ? Shade.GOLD.get() : Shade.MUTED.get());
            firstColumn = column == 0;
            lastColumn = column == table.getColumnCount() - 1;
            order = SortOrder.UNSORTED;
            if (table.getRowSorter() != null && !table.getRowSorter().getSortKeys().isEmpty()) {
                RowSorter.SortKey key = table.getRowSorter().getSortKeys().get(0);
                if (key.getColumn() == modelColumn) {
                    order = key.getSortOrder();
                }
            }
            return this;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(super.getPreferredSize().width, UiScale.px(TITLE_HEIGHT));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            // One box with round ends goes behind all the titles, so an inner title draws past its own sides
            int corner = UiScale.px(14);
            boolean fromLeft = getComponentOrientation().isLeftToRight();
            boolean roundLeft = fromLeft ? firstColumn : lastColumn;
            boolean roundRight = fromLeft ? lastColumn : firstColumn;
            int left = roundLeft ? 0 : -corner;
            int right = roundRight ? getWidth() : getWidth() + corner;
            pen.setColor(Shade.FIELD.get());
            pen.fill(new RoundRectangle2D.Double(left, 0, right - left, getHeight(), corner, corner));
            if (order == SortOrder.ASCENDING || order == SortOrder.DESCENDING) {
                paintTriangle(pen, fromLeft);
            }
            pen.dispose();
            super.paintComponent(graphics);
        }

        // The triangle points up when the smallest value is first
        private void paintTriangle(Graphics2D pen, boolean fromLeft) {
            int half = UiScale.px(4);
            int textWidth = getFontMetrics(getFont()).stringWidth(getText());
            int textStart = getHorizontalAlignment() == SwingConstants.CENTER ? (getWidth() - textWidth) / 2
                    : UiScale.px(SIDE_SPACE);
            int textEnd = textStart + textWidth + UiScale.px(9);
            int x = Math.min(textEnd, getWidth() - half - 1);
            if (!fromLeft) {
                x = getWidth() - x;
            }
            int middle = getHeight() / 2;
            int tip = order == SortOrder.ASCENDING ? middle - half / 2 - 1 : middle + half / 2 + 1;
            int base = order == SortOrder.ASCENDING ? middle + half / 2 + 1 : middle - half / 2 - 1;
            pen.setColor(getForeground());
            pen.fillPolygon(new Polygon(new int[] {x - half, x + half, x}, new int[] {base, base, tip}, 3));
        }
    }
}
