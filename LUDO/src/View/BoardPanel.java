package View;

import Model.Board;
import Model.GamePiece;
import Model.Player;
import Model.PlayerColor;
import Model.Square;
import Model.SquareType;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Draws the Easy board and the pieces, and reports which piece the player clicked.
 *
 * The panel only reads the board and the players from the model. It never decides whether
 * a move is legal. It just draws a black ring around the pieces the game says may move,
 * and when the player clicks a piece it tells the listener which piece it was.
 *
 * The size of a cell is worked out again every time we paint, from the size of the panel.
 * That way the whole board always fits and grows or shrinks with the window.
 */
public class BoardPanel extends JPanel {

    private static final Color LINE_COLOR = new Color(120, 130, 140);

    // Remembers where a piece was drawn, so a mouse click can be matched to a piece
    private static class PieceOnScreen {
        private final GamePiece piece;
        private final Rectangle area;

        PieceOnScreen(GamePiece piece, Rectangle area) {
            this.piece = piece;
            this.area = area;
        }
    }

    private Board board;
    private List<Player> players = List.of();
    private List<GamePiece> highlightedPieces = List.of();
    private final List<PieceOnScreen> piecesOnScreen = new ArrayList<>();
    private Consumer<GamePiece> pieceClickListener;

    // These two are set at the start of every paint
    private int cellSize;
    private Point boardCorner = new Point(0, 0);

    public BoardPanel() {
        setPreferredSize(new Dimension(600, 600));
        setBackground(Color.WHITE);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    reportClickedPiece(event.getPoint());
                }
            }
        });
    }

    /**
     * Gives the panel the board and the players to draw.
     */
    
    public void showBoard(Board boardToShow, List<Player> playersToShow) {
        this.board = boardToShow;
        this.players = List.copyOf(playersToShow);
        repaint();
    }

    /**
     * Marks the pieces that may move now. An empty list removes all marks.
     */
    public void setHighlightedPieces(List<GamePiece> piecesToHighlight) {
        this.highlightedPieces = List.copyOf(piecesToHighlight);
        repaint();
    }

    /**
     * The listener gets the piece the player clicked. Clicks on empty places are ignored. 
     */
    public void addPieceClickListener(Consumer<GamePiece> listener) {
        this.pieceClickListener = listener;
    }

    private void reportClickedPiece(Point clickPoint) {
        if (pieceClickListener == null) {
            return;
        }
        // Pieces of different players can share a square and overlap on the screen. If the
        // click hits several pieces, we prefer one with a black ring, because that is the
        // piece the player most likely meant. Otherwise we take the piece drawn on top.
        GamePiece clickedPiece = null;
        for (int index = piecesOnScreen.size() - 1; index >= 0; index--) {
            PieceOnScreen pieceOnScreen = piecesOnScreen.get(index);
            if (!pieceOnScreen.area.contains(clickPoint)) {
                continue;
            }
            if (highlightedPieces.contains(pieceOnScreen.piece)) {
                clickedPiece = pieceOnScreen.piece;
                break;
            }
            if (clickedPiece == null) {
                clickedPiece = pieceOnScreen.piece;
            }
        }
        if (clickedPiece != null) {
            pieceClickListener.accept(clickedPiece);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        piecesOnScreen.clear();
        if (board == null) {
            return;
        }
        Graphics2D pen = (Graphics2D) graphics;
        // Smooth edges make the circles and the star look much nicer
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        cellSize = Math.min(getWidth(), getHeight()) / BoardLayout.GRID_SIZE;
        int boardWidth = cellSize * BoardLayout.GRID_SIZE;
        boardCorner = new Point((getWidth() - boardWidth) / 2, (getHeight() - boardWidth) / 2);

        drawCastles(pen);
        drawTrack(pen);
        drawHomePaths(pen);
        drawCenter(pen);
        drawPieces(pen);
    }

    private void drawCastles(Graphics2D pen) {
        for (PlayerColor color : PlayerColor.values()) {
            Point corner = BoardLayout.getCastleCorner(color);
            pen.setColor(ColorPalette.colorFor(color));
            pen.fillRect(cellX(corner.x), cellY(corner.y), 6 * cellSize, 6 * cellSize);
            // The white inner square where the four pieces wait
            pen.setColor(Color.WHITE);
            pen.fillRect(cellX(corner.x + 1), cellY(corner.y + 1), 4 * cellSize, 4 * cellSize);
        }
    }

    // Only the Easy cross is drawn for now, the outer rings of Medium and Hard come next
    private void drawTrack(Graphics2D pen) {
        for (Square square : board.getRing(0)) {
            Point cell = BoardLayout.getTrackCell(square.getIndexInPath());
            if (square.getType() == SquareType.START) {
                fillCell(pen, cell, ColorPalette.colorFor(square.getColor()));
                drawTextInCell(pen, cell, "#", Color.WHITE);
            } else {
                fillCell(pen, cell, Color.WHITE);
            }
            if (square.getType() == SquareType.SAFE) {
                drawStar(pen, cell);
            }
            if (square.getType() == SquareType.ARROW) {
                drawArrow(pen, cell, square);
            }
        }
    }

    private void drawHomePaths(Graphics2D pen) {
        for (PlayerColor color : PlayerColor.values()) {
            for (Square square : board.getHomePath(color)) {
                fillCell(pen, BoardLayout.getHomePathCell(color, square.getIndexInPath()), ColorPalette.colorFor(color));
            }
        }
    }

    // The middle 3 by 3 cells are split into four triangles, one per color, as in the spec picture
    private void drawCenter(Graphics2D pen) {
        int left = cellX(6);
        int top = cellY(6);
        int right = cellX(9);
        int bottom = cellY(9);
        int middleX = (left + right) / 2;
        int middleY = (top + bottom) / 2;
        fillTriangle(pen, PlayerColor.GREEN, left, top, left, bottom, middleX, middleY);
        fillTriangle(pen, PlayerColor.YELLOW, left, top, right, top, middleX, middleY);
        fillTriangle(pen, PlayerColor.BLUE, right, top, right, bottom, middleX, middleY);
        fillTriangle(pen, PlayerColor.RED, left, bottom, right, bottom, middleX, middleY);
    }

    private void fillTriangle(Graphics2D pen, PlayerColor color, int x1, int y1, int x2, int y2, int x3, int y3) {
        pen.setColor(ColorPalette.colorFor(color));
        pen.fillPolygon(new int[] {x1, x2, x3}, new int[] {y1, y2, y3}, 3);
    }

    private void drawPieces(Graphics2D pen) {
        // Counts how many pieces we already drew on each spot, so pieces that share a square
        // are moved a little to the side and do not hide each other
        Map<String, Integer> piecesPerSpot = new HashMap<>();
        for (Player player : players) {
            for (GamePiece piece : player.getPieces()) {
                Point2D.Double spot = findSpotOfPiece(piece);
                String spotKey = spot.x + " " + spot.y;
                int alreadyThere = piecesPerSpot.getOrDefault(spotKey, 0);
                piecesPerSpot.put(spotKey, alreadyThere + 1);
                double shift = 0.15 * alreadyThere;
                drawPiece(pen, piece, spot.x + shift, spot.y + shift);
            }
        }
    }

    // Finds the middle of the place where the piece stands, in cell units
    private Point2D.Double findSpotOfPiece(GamePiece piece) {
        if (piece.isInCastle()) {
            return BoardLayout.getCastleSpot(piece.getOwnerColor(), piece.getPieceNumber());
        }
        if (piece.isFinished()) {
            return BoardLayout.getFinishSpot(piece.getOwnerColor());
        }
        Square square = board.getSquareOnRoute(piece.getOwnerColor(), piece.getRoutePosition());
        Point cell;
        if (square.isOnHomePath()) {
            cell = BoardLayout.getHomePathCell(piece.getOwnerColor(), square.getIndexInPath());
        } else {
            cell = BoardLayout.getTrackCell(square.getIndexInPath());
        }
        return new Point2D.Double(cell.x + 0.5, cell.y + 0.5);
    }

    private void drawPiece(Graphics2D pen, GamePiece piece, double centerX, double centerY) {
        int diameter = (int) (cellSize * 0.7);
        int left = boardCorner.x + (int) (centerX * cellSize) - diameter / 2;
        int top = boardCorner.y + (int) (centerY * cellSize) - diameter / 2;
        Rectangle area = new Rectangle(left, top, diameter, diameter);

        if (highlightedPieces.contains(piece)) {
            // A thick black ring shows the player which pieces may move now
            pen.setColor(Color.BLACK);
            pen.setStroke(new BasicStroke(4));
            pen.drawOval(left - 4, top - 4, diameter + 8, diameter + 8);
        }
        pen.setColor(ColorPalette.colorFor(piece.getOwnerColor()));
        pen.fillOval(left, top, diameter, diameter);
        pen.setColor(Color.BLACK);
        pen.setStroke(new BasicStroke(1.5f));
        pen.drawOval(left, top, diameter, diameter);
        drawCenteredText(pen, String.valueOf(piece.getPieceNumber()), area, Color.WHITE);

        piecesOnScreen.add(new PieceOnScreen(piece, area));
    }

    private void fillCell(Graphics2D pen, Point cell, Color fillColor) {
        pen.setColor(fillColor);
        pen.fillRect(cellX(cell.x), cellY(cell.y), cellSize, cellSize);
        pen.setColor(LINE_COLOR);
        pen.setStroke(new BasicStroke(1));
        pen.drawRect(cellX(cell.x), cellY(cell.y), cellSize, cellSize);
    }

    // A simple five point star made of ten corners, every second corner is closer to the middle
    private void drawStar(Graphics2D pen, Point cell) {
        double middleX = cellX(cell.x) + cellSize / 2.0;
        double middleY = cellY(cell.y) + cellSize / 2.0;
        double outerRadius = cellSize * 0.38;
        double innerRadius = outerRadius * 0.45;
        Polygon star = new Polygon();
        for (int corner = 0; corner < 10; corner++) {
            double radius = corner % 2 == 0 ? outerRadius : innerRadius;
            double angle = Math.PI / 5 * corner - Math.PI / 2;
            star.addPoint((int) (middleX + radius * Math.cos(angle)), (int) (middleY + radius * Math.sin(angle)));
        }
        pen.setColor(Color.DARK_GRAY);
        pen.setStroke(new BasicStroke(1.5f));
        pen.drawPolygon(star);
    }

    // A small triangle in the color of the arrow that points into its home path
    private void drawArrow(Graphics2D pen, Point cell, Square square) {
        Point direction = BoardLayout.getArrowDirection(square.getColor());
        double middleX = cellX(cell.x) + cellSize / 2.0;
        double middleY = cellY(cell.y) + cellSize / 2.0;
        double length = cellSize * 0.3;
        // The tip goes forward in the arrow direction, the two back corners go sideways
        int tipX = (int) (middleX + direction.x * length);
        int tipY = (int) (middleY + direction.y * length);
        int backLeftX = (int) (middleX - direction.x * length - direction.y * length);
        int backLeftY = (int) (middleY - direction.y * length + direction.x * length);
        int backRightX = (int) (middleX - direction.x * length + direction.y * length);
        int backRightY = (int) (middleY - direction.y * length - direction.x * length);
        pen.setColor(ColorPalette.colorFor(square.getColor()));
        pen.fillPolygon(new int[] {tipX, backLeftX, backRightX}, new int[] {tipY, backLeftY, backRightY}, 3);
    }

    private void drawTextInCell(Graphics2D pen, Point cell, String text, Color textColor) {
        drawCenteredText(pen, text, new Rectangle(cellX(cell.x), cellY(cell.y), cellSize, cellSize), textColor);
    }

    private void drawCenteredText(Graphics2D pen, String text, Rectangle area, Color textColor) {
        pen.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, area.height / 2)));
        FontMetrics metrics = pen.getFontMetrics();
        int textX = area.x + (area.width - metrics.stringWidth(text)) / 2;
        int textY = area.y + (area.height - metrics.getHeight()) / 2 + metrics.getAscent();
        pen.setColor(textColor);
        pen.drawString(text, textX, textY);
    }

    // Turns a column or a row of the grid into a pixel position on the panel
    private int cellX(int column) {
        return boardCorner.x + column * cellSize;
    }

    private int cellY(int row) {
        return boardCorner.y + row * cellSize;
    }
}
