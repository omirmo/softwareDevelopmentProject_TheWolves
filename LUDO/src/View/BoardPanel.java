package View;

import Model.Board;
import Model.DiceRollResult;
import Model.GamePiece;
import Model.Player;
import Model.PlayerColor;
import Model.Square;
import Model.SquareType;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.ToolTipManager;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Draws the board of any level and the pieces, and reports which piece the player clicked.
 *
 * The panel only reads the board and the players from the model. It never decides whether
 * a move is legal. It just draws a black ring around the pieces the game says may move,
 * and when the player clicks a piece it tells the listener which piece it was.
 *
 * The size of a cell is worked out again every time we paint, from the size of the panel.
 * That way the whole board always fits and grows or shrinks with the window.
 */
public class BoardPanel extends JPanel {

    // Remembers where a piece was drawn, so a mouse click can be matched to a piece
    private static class PieceOnScreen {
        private final GamePiece piece;
        private final Rectangle area;
        // The outline of the piece from its foot to its head
        private final Shape outline;

        PieceOnScreen(GamePiece piece, Rectangle area, Shape outline) {
            this.piece = piece;
            this.area = area;
            this.outline = outline;
        }

        // Only a click on the piece itself counts, not one on the corners of the box around it
        boolean isHitBy(Point clickPoint) {
            return outline.contains(clickPoint);
        }
    }

    // One piece with the place and the size it gets on the board and its height above it, all in cells
    private static class PieceToDraw {
        private final GamePiece piece;
        private final double right;
        private final double down;
        private final double size;
        private final double height;

        PieceToDraw(GamePiece piece, double right, double down, double size, double height) {
            this.piece = piece;
            this.right = right;
            this.down = down;
            this.size = size;
            this.height = height;
        }
    }

    // How big a piece is when it stands alone on its square, as a part of the square
    private static final double FULL_PIECE_SIZE = 0.7;
    // The free edge of the card around the squares, in a window of the normal size
    private static final int CARD_EDGE = 9;
    // The frame of a castle around the place where the pieces wait, as a part of one square
    private static final double CASTLE_FRAME = 0.55;
    // The purple of a gift on the dark board, brighter so it is easy to see
    private static final Color DARK_SURPRISE_COLOR = new Color(206, 140, 240);
    // How big a piece is while it waits in its castle, as a part of one square
    private static final double CASTLE_PIECE_SIZE = 1.25;
    // The time between two pictures of the dice or the pieces in the air, about sixty in a second
    private static final int FRAME_MILLIS = 16;
    // How big a thrown die is, as a part of the board
    private static final double THROWN_DIE_SIZE = 0.085;
    // A piece stands a little under the middle of its place, so there is room for its head above
    private static final double FOOT_DOWN = 0.28;
    // A piece that is one square above the board is drawn this much higher, and this much bigger,
    // because it is nearer to the player who looks at the board from above
    private static final double LIFT = 0.5;
    private static final double GROW = 0.28;
    // A piece that shares its square fills this part of its cell of the grid, the rest is a gap
    private static final double GRID_PIECE_PART = 0.9;

    /**
     * Where one piece stands inside its square and how big it is, all as parts of one square.
     * Right and down move the middle of the piece away from the middle of the square.
     */
    static final class PiecePlace {
        final double right;
        final double down;
        final double size;

        PiecePlace(double right, double down, double size) {
            this.right = right;
            this.down = down;
            this.size = size;
        }
    }

    private Board board;
    // Made again for every new board, because each level has a different number of rings
    private BoardLayout layout = new BoardLayout(1);
    // Knows the explanation of every square, null until the first board is shown
    private SquareHelp squareHelp;
    private List<Player> players = List.of();
    private List<GamePiece> highlightedPieces = List.of();
    private final List<PieceOnScreen> piecesOnScreen = new ArrayList<>();
    private Consumer<GamePiece> pieceClickListener;
    // Hears which piece the mouse points at now, or null when it points at no piece
    private Consumer<GamePiece> pieceHoverListener;
    // The piece the mouse pointed at last, and where the mouse is. The point is null outside the board.
    private GamePiece hoveredPiece;
    private Point mousePoint;
    // The piece of the landing preview and the route position it would reach. The game decides
    // the position, the panel only draws it. NOT_ON_ROUTE means no preview is shown.
    private GamePiece previewPiece;
    private int previewPosition = GamePiece.NOT_ON_ROUTE;
    // Where the preview was drawn in the last paint, null when nothing was drawn
    private Rectangle previewArea;
    // Where every piece stood after the last showBoard, so the next one can see what moved
    private Map<GamePiece, Integer> lastPicture = Map.of();
    // The pieces that jump from square to square on the screen right now, and the time they started
    private final List<PieceWalk> walks = new ArrayList<>();
    private long walkStart = 0;
    private final Timer walkTimer = new Timer(FRAME_MILLIS, event -> nextWalkFrame());
    // Hears every time a walking piece comes down on a square. It gets true when it was the last square.
    private Consumer<Boolean> stepListener;
    // How many landings of the walks of now the listener already heard about
    private int reportedLandings = 0;
    // The place of every piece when nothing moves. While pieces walk, the old places are kept too,
    // because everything else on the board stays as it was until they arrive.
    private Map<GamePiece, PieceToDraw> places = Map.of();
    private Map<GamePiece, PieceToDraw> oldPlaces = Map.of();
    // The squares with a Double Block and the color of its owner, now and before the last change
    private Map<Square, PlayerColor> blocks = Map.of();
    private Map<Square, PlayerColor> oldBlocks = Map.of();
    // The short marks of the last change and the time they appeared, they fade away by themselves
    private List<BoardMarks.EventMark> eventMarks = List.of();
    private long eventMarksStart = 0;
    private final Timer fadeTimer = new Timer(100, event -> fadeMarks());

    // The dice that fly over the board right now, the time their throw started and the roll they show
    private final List<DiceThrow> thrownDice = new ArrayList<>();
    private long throwStart = 0;
    private DiceRollResult thrownRoll;
    private final Timer throwTimer = new Timer(FRAME_MILLIS, event -> nextThrowFrame());
    private final Random throwRandom = new Random();
    // Hears that the dice lie on the board and everything on it stands still again
    private Runnable stillListener;

    // The squares of the board as a ready picture, kept only while something moves
    private transient BufferedImage squaresPicture;
    private boolean squaresPictureDark = false;

    // These two are set at the start of every paint
    private int cellSize;
    private Point boardCorner = new Point(0, 0);

    public BoardPanel() {
        setPreferredSize(new Dimension(600, 600));
        // The board draws its own card, and the background of the game shows around it
        setOpaque(false);
        // One listener hears the clicks, and the moves of the mouse for the landing preview
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    reportClickedPiece(event.getPoint());
                }
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                mousePoint = event.getPoint();
                reportHoveredPiece(pieceAt(mousePoint));
            }

            @Override
            public void mouseExited(MouseEvent event) {
                mousePoint = null;
                reportHoveredPiece(null);
            }
        };
        // Now Java asks getToolTipText what to explain when the mouse rests on the board
        ToolTipManager.sharedInstance().registerComponent(this);
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    /**
     * The explanation of the square under the mouse. While something moves nothing is explained, so
     * no box hides the dice or the pieces.
     */
    @Override
    public String getToolTipText(MouseEvent event) {
        if (squareHelp == null || isMoving() || cellSize == 0) {
            return null;
        }
        int column = Math.floorDiv(event.getX() - boardCorner.x, cellSize);
        int row = Math.floorDiv(event.getY() - boardCorner.y, cellSize);
        return HoverHelp.of(squareHelp.textAt(column, row));
    }

    /**
     * Gives the panel the board and the players to draw.
     */
    public void showBoard(Board boardToShow, List<Player> playersToShow) {
        boolean newBoard = boardToShow != board;
        if (newBoard) {
            layout = new BoardLayout(boardToShow.getRingCount());
            squaresPicture = null;
            squareHelp = new SquareHelp(boardToShow, layout);
        }
        this.board = boardToShow;
        this.players = List.copyOf(playersToShow);
        followChanges(newBoard);
        repaint();
    }

    // Compares the new places of the pieces with the last ones. A piece that stands somewhere else now
    // jumps there square by square, and the changes get short marks. The screen refreshes often
    // without any change, that never stops a walk. A new change ends the older walks and marks at
    // once, because the new places are the true ones.
    private void followChanges(boolean newBoard) {
        Map<GamePiece, Integer> picture = BoardChanges.picture(players);
        if (newBoard) {
            walks.clear();
            eventMarks = List.of();
            findPlaces();
        } else if (BoardChanges.anyChange(lastPicture, picture)) {
            walks.clear();
            findPlaces();
            if (BoardOptions.isAnimations()) {
                startWalks(BoardChanges.walksBetween(lastPicture, picture));
            }
            eventMarks = BoardMarks.marksBetween(board, lastPicture, picture);
            // The marks show where the pieces landed, so their time starts when the pieces arrive
            eventMarksStart = System.currentTimeMillis() + walkMillis();
            fadeTimer.restart();
        }
        lastPicture = picture;
        if (walks.isEmpty()) {
            walkTimer.stop();
        } else if (!walkTimer.isRunning()) {
            walkTimer.start();
        }
    }

    // First the pieces that move go to their new squares. A piece that is sent home waits until they
    // arrive, so everybody sees who captured it, and then it jumps back to its castle.
    private void startWalks(List<BoardChanges.Walk> changes) {
        for (BoardChanges.Walk change : changes) {
            if (!change.isSentHome()) {
                walks.add(new PieceWalk(change, board.getFinishPosition(), 0));
            }
        }
        int arrived = walkMillis();
        for (BoardChanges.Walk change : changes) {
            if (change.isSentHome()) {
                walks.add(new PieceWalk(change, board.getFinishPosition(), arrived));
            }
        }
        walkStart = System.currentTimeMillis();
        reportedLandings = 0;
    }

    // The time until the last piece has arrived, 0 when no piece walks
    private int walkMillis() {
        int end = 0;
        for (PieceWalk walk : walks) {
            end = Math.max(end, walk.getEndMillis());
        }
        return end;
    }

    // Works out the place of every piece and the Double Blocks, and remembers the ones from before
    private void findPlaces() {
        oldPlaces = places;
        oldBlocks = blocks;
        places = placesOfPieces();
        blocks = BoardMarks.findBlocks(board, players);
    }

    // Lets the short marks fade, and removes them when they cannot be seen any more
    private void fadeMarks() {
        if (System.currentTimeMillis() - eventMarksStart >= BoardMarks.LIFE_MILLIS) {
            eventMarks = List.of();
            fadeTimer.stop();
        }
        repaint();
    }

    // One picture of the walks. After the last one all the pieces stand on their real squares.
    private void nextWalkFrame() {
        long millis = System.currentTimeMillis() - walkStart;
        reportLandings(millis);
        if (millis >= walkMillis()) {
            finishWalks();
        }
        repaint();
    }

    // Tells the listener that a piece came down on a square since the last picture. When the computer
    // was slow and more than one landing passed, it is told only once, so the sounds never pile up.
    void reportLandings(double millis) {
        int landings = 0;
        int all = 0;
        for (PieceWalk walk : walks) {
            landings += walk.countLandings(millis);
            all += walk.getStops().size() - 1;
        }
        if (landings > reportedLandings) {
            reportedLandings = landings;
            if (stepListener != null) {
                stepListener.accept(landings == all);
            }
        }
    }

    /**
     * Sets who hears every step of a walking piece, for example to play a sound. The listener gets true
     * when the piece came down on its last square, and false for every square on the way.
     */
    public void setStepListener(Consumer<Boolean> stepListener) {
        this.stepListener = stepListener;
    }

    /**
     * Ends all the walks now. The timer calls it when the time is over, and the tests call it by hand.
     */
    void finishWalks() {
        walks.clear();
        walkTimer.stop();
        reportStill();
    }

    // Shows the walks as they look after this time. Used by the tests.
    void setWalkMillis(int millis) {
        walkStart = System.currentTimeMillis() - millis;
    }

    // The pieces that walk now. Used by the tests.
    List<PieceWalk> getWalks() {
        return List.copyOf(walks);
    }

    /**
     * True while the dice are in the air or a piece still walks on the screen. The keys of the
     * game wait until everything stands still.
     */
    public boolean isMoving() {
        return !walks.isEmpty() || !thrownDice.isEmpty();
    }

    /**
     * The listener hears every time the dice or the pieces moved and now everything stands still.
     */
    public void setStillListener(Runnable listener) {
        this.stillListener = listener;
    }

    private void reportStill() {
        if (!isMoving() && stillListener != null) {
            stillListener.run();
        }
    }

    /**
     * Throws the dice of this roll onto the board. They come from the side of the card with the Roll
     * dice button, and they stop in the middle on the result of the roll. A throw that is still
     * running ends at once. With the animations off nothing is thrown.
     */
    public void throwDice(DiceRollResult roll) {
        stopDice();
        if (!BoardOptions.isAnimations()) {
            return;
        }
        thrownRoll = roll;
        // The card is on the right side, and in Hebrew and Arabic it is on the left side
        double side = getComponentOrientation().isLeftToRight() ? 1.08 : -0.08;
        boolean twoDice = roll.hasMultiplierDice();
        thrownDice.add(new DiceThrow(roll.getStepDiceValue(), DicePanel.STEP_FACES, DicePanel.STEP_DIE_COLOR,
                DicePanel.STEP_DOT_COLOR, new Point2D.Double(side, 0.7),
                new Point2D.Double(twoDice ? 0.41 : 0.5, 0.5 + chance()), throwRandom));
        if (twoDice) {
            thrownDice.add(new DiceThrow(roll.getMultiplierDiceValue(),
                    roll.getMultiplierDiceType().orElseThrow().getHighestFace(), DicePanel.MULTIPLIER_DIE_COLOR,
                    Color.WHITE, new Point2D.Double(side, 0.85), new Point2D.Double(0.59, 0.5 + chance()), throwRandom));
        }
        throwStart = System.currentTimeMillis();
        throwTimer.start();
        repaint();
    }

    // A small part of the board up or down, so the dice do not always stop on the same point
    private double chance() {
        return (throwRandom.nextDouble() - 0.5) * 0.08;
    }

    // Takes the dice from the board without telling anybody
    void stopDice() {
        throwTimer.stop();
        thrownDice.clear();
        thrownRoll = null;
        repaint();
    }

    // One picture of the throw. After the last one the dice leave the board.
    private void nextThrowFrame() {
        if (System.currentTimeMillis() - throwStart >= DiceThrow.WHOLE_MILLIS) {
            finishThrow();
        }
        repaint();
    }

    /**
     * Ends the throw now. The timer calls it when the time is over, and the tests call it by hand.
     */
    void finishThrow() {
        stopDice();
        reportStill();
    }

    // The roll of the dice in the air, null when no dice fly. Used by the tests.
    DiceRollResult getThrownRoll() {
        return thrownRoll;
    }

    // The dice in the air. Used by the tests.
    List<DiceThrow> getThrownDice() {
        return List.copyOf(thrownDice);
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

    /**
     * The listener hears the piece the mouse points at every time it changes, and null when the
     * mouse leaves the pieces. The game uses it to show where that piece would land.
     */
    public void addPieceHoverListener(Consumer<GamePiece> listener) {
        this.pieceHoverListener = listener;
    }

    // Tells the listener only about a change, so moving inside one piece does not ask again and again
    private void reportHoveredPiece(GamePiece piece) {
        if (piece == hoveredPiece) {
            return;
        }
        hoveredPiece = piece;
        if (pieceHoverListener != null) {
            pieceHoverListener.accept(piece);
        }
    }

    /**
     * Tells the listener again which piece is under the mouse now. The game calls it after every
     * new state, so a player who keeps the mouse on a piece sees the preview of the new roll.
     */
    public void reportHoverAgain() {
        hoveredPiece = null;
        if (mousePoint != null) {
            reportHoveredPiece(pieceAt(mousePoint));
        }
    }

    /**
     * Shows where this piece would land. The route position comes from the game, and
     * NOT_ON_ROUTE, for a piece that cannot move, removes the preview.
     */
    public void showLandingPreview(GamePiece piece, int routePosition) {
        if (piece == null || routePosition == GamePiece.NOT_ON_ROUTE) {
            clearLandingPreview();
            return;
        }
        previewPiece = piece;
        previewPosition = routePosition;
        repaint();
    }

    /**
     * Removes the landing preview, for example after a move or when the turn passes.
     */
    public void clearLandingPreview() {
        previewPiece = null;
        previewPosition = GamePiece.NOT_ON_ROUTE;
        repaint();
    }

    // The piece of the preview, null when no preview is shown. Used by the tests.
    GamePiece getPreviewPiece() {
        return previewPiece;
    }

    // Where the preview was drawn in the last paint, null when nothing was drawn. Used by the tests.
    Rectangle getPreviewArea() {
        return previewArea;
    }

    // Where this piece was drawn in the last paint, null when it was not drawn. Used by the tests.
    Rectangle areaOf(GamePiece piece) {
        for (PieceOnScreen pieceOnScreen : piecesOnScreen) {
            if (pieceOnScreen.piece == piece) {
                return pieceOnScreen.area;
            }
        }
        return null;
    }

    private void reportClickedPiece(Point clickPoint) {
        if (pieceClickListener == null) {
            return;
        }
        GamePiece clickedPiece = pieceAt(clickPoint);
        if (clickedPiece != null) {
            pieceClickListener.accept(clickedPiece);
        }
    }

    // The piece drawn at this point, or null when the point is on no piece
    private GamePiece pieceAt(Point point) {
        // Pieces that share a square stand side by side, so a click hits one piece only.
        // If a click ever hits more than one, we prefer one with a black ring, because that is
        // the piece the player most likely meant. Otherwise we take the piece drawn last.
        GamePiece foundPiece = null;
        for (int index = piecesOnScreen.size() - 1; index >= 0; index--) {
            PieceOnScreen pieceOnScreen = piecesOnScreen.get(index);
            if (!pieceOnScreen.isHitBy(point)) {
                continue;
            }
            if (highlightedPieces.contains(pieceOnScreen.piece)) {
                foundPiece = pieceOnScreen.piece;
                break;
            }
            if (foundPiece == null) {
                foundPiece = pieceOnScreen.piece;
            }
        }
        return foundPiece;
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

        // The board lies on a card, and a small edge of the card stays free around the squares
        int edge = UiScale.px(CardPanel.SHADOW + CARD_EDGE);
        cellSize = Math.max(1, (Math.min(getWidth(), getHeight()) - 2 * edge) / layout.getGridSize());
        int boardWidth = cellSize * layout.getGridSize();
        boardCorner = new Point((getWidth() - boardWidth) / 2, (getHeight() - boardWidth) / 2);

        if (isMoving()) {
            drawSquaresFast(pen, edge, boardWidth);
        } else {
            // Nothing moves, so the kept picture is not needed and the next movement makes a new one
            squaresPicture = null;
            drawSquares(pen, edge, boardWidth);
        }
        if (BoardOptions.isMarks()) {
            drawMarks(pen);
        }
        drawLandingPreview(pen);
        drawPieces(pen);
        // The dice fly over everything
        long throwTime = System.currentTimeMillis() - throwStart;
        for (DiceThrow die : thrownDice) {
            die.draw(pen, throwTime, boardCorner.x, boardCorner.y, boardWidth, boardWidth * THROWN_DIE_SIZE);
        }
    }

    // The card and all the squares, everything that stays the same while a piece or a die moves
    private void drawSquares(Graphics2D pen, int edge, int boardWidth) {
        CardPanel.paintCard(pen, boardCorner.x - edge, boardCorner.y - edge, boardWidth + 2 * edge, boardWidth + 2 * edge);
        drawCastles(pen);
        drawTrack(pen);
        drawHomePaths(pen);
        drawCenter(pen);
        if (BoardOptions.isColorblind()) {
            drawColorblindMarks(pen);
        }
    }

    // While something moves the board is painted about sixty times in a second. The Hard board has
    // hundreds of squares, so we draw them once into a picture and then only show this picture. The
    // picture has the real points of the screen, so it stays sharp on a screen with a bigger scale.
    private void drawSquaresFast(Graphics2D pen, int edge, int boardWidth) {
        double scale = pen.getTransform().getScaleX();
        int wide = (int) Math.ceil(getWidth() * scale);
        int high = (int) Math.ceil(getHeight() * scale);
        if (squaresPicture == null || squaresPicture.getWidth() != wide || squaresPicture.getHeight() != high
                || squaresPictureDark != Look.isDark()) {
            squaresPicture = new BufferedImage(wide, high, BufferedImage.TYPE_INT_ARGB_PRE);
            squaresPictureDark = Look.isDark();
            Graphics2D picturePen = squaresPicture.createGraphics();
            picturePen.setRenderingHints(pen.getRenderingHints());
            picturePen.scale(scale, scale);
            drawSquares(picturePen, edge, boardWidth);
            picturePen.dispose();
        }
        Graphics2D screenPen = (Graphics2D) pen.create();
        screenPen.scale(1 / scale, 1 / scale);
        screenPen.drawImage(squaresPicture, 0, 0, null);
        screenPen.dispose();
    }

    private void drawCastles(Graphics2D pen) {
        for (PlayerColor color : PlayerColor.values()) {
            Point corner = layout.getCastleCorner(color);
            pen.setColor(ColorPalette.colorFor(color));
            pen.fill(new RoundRectangle2D.Double(cellX(corner.x), cellY(corner.y), 6 * cellSize, 6 * cellSize,
                    cellSize * 0.3, cellSize * 0.3));
            // The round place inside where the four pieces wait has the color of the card
            double frame = CASTLE_FRAME * cellSize;
            pen.setColor(Shade.CARD.get());
            pen.fill(new RoundRectangle2D.Double(cellX(corner.x) + frame, cellY(corner.y) + frame,
                    6 * cellSize - 2 * frame, 6 * cellSize - 2 * frame, cellSize * 1.3, cellSize * 1.3));
        }
    }

    // Draws every ring, from the cross in the middle to the outer ring of Hard
    private void drawTrack(Graphics2D pen) {
        for (int ringNumber = 0; ringNumber < board.getRingCount(); ringNumber++) {
            for (Square square : board.getRing(ringNumber)) {
                drawTrackSquare(pen, square);
            }
        }
    }

    private void drawTrackSquare(Graphics2D pen, Square square) {
        Point cell = layout.getTrackCell(square);
        if (square.getType() == SquareType.START) {
            fillCell(pen, cell, ColorPalette.colorFor(square.getColor()));
            drawTextInCell(pen, cell, "#", Color.WHITE);
        } else if (square.getType() == SquareType.QUESTION) {
            // The question level shows in the color of the square, like the table of the spec
            fillCell(pen, cell, ColorPalette.lightColorFor(square.getQuestionDifficulty()));
            drawTextInCell(pen, cell, "?", ColorPalette.darkColorFor(square.getQuestionDifficulty()));
        } else {
            fillCell(pen, cell, Look.colors().getSquare());
        }
        if (square.getType() == SquareType.SAFE) {
            drawStar(pen, cell);
        }
        if (square.getType() == SquareType.ARROW) {
            drawArrow(pen, cell, square);
        }
        if (square.getType() == SquareType.SURPRISE) {
            drawGift(pen, cell);
        }
    }

    private void drawHomePaths(Graphics2D pen) {
        for (PlayerColor color : PlayerColor.values()) {
            for (Square square : board.getHomePath(color)) {
                fillCell(pen, layout.getHomePathCell(color, square.getIndexInPath()), ColorPalette.colorFor(color));
            }
        }
    }

    // The middle 3 by 3 cells are split into four triangles, one per color, as in the spec picture
    private void drawCenter(Graphics2D pen) {
        Point centerCorner = layout.getCenterCorner();
        int left = cellX(centerCorner.x);
        int top = cellY(centerCorner.y);
        int right = cellX(centerCorner.x + 3);
        int bottom = cellY(centerCorner.y + 3);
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

    // Finds the place of every piece on the board when nothing moves
    private Map<GamePiece, PieceToDraw> placesOfPieces() {
        // First we count the pieces on every spot, so the pieces that share a square can stand
        // side by side inside it and never hide each other
        Map<String, Integer> piecesPerSpot = new HashMap<>();
        for (Player player : players) {
            for (GamePiece piece : player.getPieces()) {
                piecesPerSpot.merge(spotKey(findSpot(piece, BoardChanges.placeOf(piece))), 1, Integer::sum);
            }
        }
        // Then every piece gets its own place in its spot
        Map<GamePiece, PieceToDraw> found = new HashMap<>();
        Map<String, Integer> piecesPlaced = new HashMap<>();
        for (Player player : players) {
            for (GamePiece piece : player.getPieces()) {
                Point2D.Double spot = findSpot(piece, BoardChanges.placeOf(piece));
                String key = spotKey(spot);
                int index = piecesPlaced.getOrDefault(key, 0);
                piecesPlaced.put(key, index + 1);
                PiecePlace place = placesInSquare(piecesPerSpot.get(key)).get(index);
                // A castle has more room than a square, so its waiting pieces are bigger
                double size = piece.isInCastle() ? CASTLE_PIECE_SIZE : place.size;
                found.put(piece, new PieceToDraw(piece, spot.x + place.right, spot.y + place.down, size, 0));
            }
        }
        return found;
    }

    private void drawPieces(Graphics2D pen) {
        double millis = System.currentTimeMillis() - walkStart;
        // While some pieces walk, all the others keep their old places
        Map<GamePiece, PieceToDraw> standing = new HashMap<>(walks.isEmpty() ? places : oldPlaces);
        List<PieceToDraw> walking = new ArrayList<>();
        for (PieceWalk walk : walks) {
            if (!walk.isWaiting(millis)) {
                standing.remove(walk.getPiece());
                walking.add(placeOnTheWay(walk, millis));
            }
        }
        // A piece is higher than its square. So we draw from the top of the board to the bottom, and a
        // piece that stands in front covers a little of the piece behind it, like on a real table.
        List<PieceToDraw> toDraw = new ArrayList<>(standing.values());
        toDraw.sort(Comparator.comparingDouble((PieceToDraw piece) -> piece.down).thenComparingDouble(piece -> piece.right));
        // The pieces that walk come last, the highest one over all the others
        walking.sort(Comparator.comparingDouble(piece -> piece.height));
        toDraw.addAll(walking);
        for (PieceToDraw next : toDraw) {
            drawPiece(pen, next);
        }
    }

    // The place of a walking piece at this moment, between the last stop and the next one
    private PieceToDraw placeOnTheWay(PieceWalk walk, double millis) {
        PieceWalk.Moment moment = walk.momentAt(millis);
        PieceToDraw from = placeAtStop(walk, moment.stop);
        PieceToDraw to = placeAtStop(walk, moment.stop + 1);
        return new PieceToDraw(walk.getPiece(), from.right + (to.right - from.right) * moment.part,
                from.down + (to.down - from.down) * moment.part, from.size + (to.size - from.size) * moment.part,
                moment.height);
    }

    // The walk starts exactly where the piece stood and ends exactly where it will stand. On the
    // squares between them the piece is in the middle at its full size.
    private PieceToDraw placeAtStop(PieceWalk walk, int stop) {
        GamePiece piece = walk.getPiece();
        if (stop == 0 && oldPlaces.containsKey(piece)) {
            return oldPlaces.get(piece);
        }
        if (stop == walk.getStops().size() - 1) {
            return places.get(piece);
        }
        Point2D.Double spot = findSpot(piece, walk.getStops().get(stop));
        return new PieceToDraw(piece, spot.x, spot.y, FULL_PIECE_SIZE, 0);
    }

    // The same spot always gives the same text, so the text can be a key of a map
    private static String spotKey(Point2D.Double spot) {
        return spot.x + " " + spot.y;
    }

    /**
     * Places the given number of pieces that share one square, so no piece hides another.
     * One piece stands in the middle at its full size. More pieces fill a grid inside the square,
     * two to four pieces a grid of 2 by 2, up to nine a grid of 3 by 3, and so on.
     * Each piece is a little smaller than its cell of the grid, so there is a gap between them.
     */
    static List<PiecePlace> placesInSquare(int count) {
        if (count < 1) {
            throw new IllegalArgumentException("A square needs at least one piece to place.");
        }
        List<PiecePlace> places = new ArrayList<>();
        if (count == 1) {
            places.add(new PiecePlace(0, 0, FULL_PIECE_SIZE));
            return places;
        }
        int columns = (int) Math.ceil(Math.sqrt(count));
        int rows = (count + columns - 1) / columns;
        double cell = 1.0 / columns;
        for (int index = 0; index < count; index++) {
            int column = index % columns;
            int row = index / columns;
            // The rows of the grid stand in the middle of the square, also when they do not fill it
            double right = (column + 0.5) * cell - 0.5;
            double down = (row + 0.5) * cell - rows * cell / 2;
            places.add(new PiecePlace(right, down, cell * GRID_PIECE_PART));
        }
        return places;
    }

    // Finds the middle of a place of this piece in cell units. The place is a route position, the
    // castle or the finish, like in the picture of the board.
    private Point2D.Double findSpot(GamePiece piece, int place) {
        if (place == BoardChanges.IN_CASTLE) {
            return layout.getCastleSpot(piece.getOwnerColor(), piece.getPieceNumber());
        }
        if (place == BoardChanges.FINISHED) {
            return layout.getFinishSpot(piece.getOwnerColor());
        }
        Point cell = cellOf(board.getSquareOnRoute(piece.getOwnerColor(), place), piece.getOwnerColor());
        return new Point2D.Double(cell.x + 0.5, cell.y + 0.5);
    }

    // Draws a piece that stands on its foot, or one that is in the air right now. The foot fills the
    // place of the piece from its left to its right side.
    private void drawPiece(Graphics2D pen, PieceToDraw place) {
        GamePiece piece = place.piece;
        double width = cellSize * place.size;
        double x = boardCorner.x + place.right * cellSize;
        double footY = boardCorner.y + place.down * cellSize + width * FOOT_DOWN;
        double height = place.height * cellSize;
        // The shadow stays on the board under the piece
        new Pawn(piece.getOwnerColor(), x, footY, width).drawShadow(pen, height);
        width = width * (1 + place.height * GROW);
        // Even a high jump on the upper edge of the board stays inside the panel
        footY = Math.max(footY - height * LIFT, width * Pawn.HEIGHT + 2);
        Pawn pawn = new Pawn(piece.getOwnerColor(), x, footY, width);
        if (highlightedPieces.contains(piece)) {
            // The ring shows which pieces may move now, dark on the light board and white on the dark one
            pawn.drawRing(pen, Look.colors().getRing());
        }
        pawn.draw(pen, piece.getPieceNumber());
        piecesOnScreen.add(new PieceOnScreen(piece, pawn.getOutline().getBounds(), pawn.getOutline()));
    }

    private void fillCell(Graphics2D pen, Point cell, Color fillColor) {
        pen.setColor(fillColor);
        pen.fillRect(cellX(cell.x), cellY(cell.y), cellSize, cellSize);
        pen.setColor(Look.colors().getLine());
        pen.setStroke(new BasicStroke(1));
        pen.drawRect(cellX(cell.x), cellY(cell.y), cellSize, cellSize);
    }

    // The star of a safe square, the same star as in the list of the squares next to the board
    private void drawStar(Graphics2D pen, Point cell) {
        drawSign(pen, cell, LineIcon.Sign.STAR, 0.6, Look.colors().getSymbol());
    }

    // Draws one of the icons of the game in the middle of a square. The size is a part of the square.
    private void drawSign(Graphics2D pen, Point cell, LineIcon.Sign sign, double size, Color color) {
        double points = cellSize * size;
        LineIcon.draw(pen, sign, cellX(cell.x) + (cellSize - points) / 2, cellY(cell.y) + (cellSize - points) / 2,
                points, color, false);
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

    // The purple gift of a surprise square, a little brighter on the dark board
    private void drawGift(Graphics2D pen, Point cell) {
        drawSign(pen, cell, LineIcon.Sign.GIFT, 0.62, surpriseColor());
    }

    static Color surpriseColor() {
        return Look.isDark() ? DARK_SURPRISE_COLOR : ColorPalette.SURPRISE_COLOR;
    }

    // A color between two colors. The part says how much of the second one is in it, from 0 to 1.
    static Color mix(Color first, Color second, double part) {
        return new Color((int) Math.round(first.getRed() + (second.getRed() - first.getRed()) * part),
                (int) Math.round(first.getGreen() + (second.getGreen() - first.getGreen()) * part),
                (int) Math.round(first.getBlue() + (second.getBlue() - first.getBlue()) * part));
    }

    private void drawTextInCell(Graphics2D pen, Point cell, String text, Color textColor) {
        drawCenteredText(pen, text, new Rectangle(cellX(cell.x), cellY(cell.y), cellSize, cellSize), textColor);
    }

    private void drawCenteredText(Graphics2D pen, String text, Rectangle area, Color textColor) {
        pen.setFont(Look.font(Font.BOLD, Math.max(10, area.height / 2)));
        FontMetrics metrics = pen.getFontMetrics();
        int textX = area.x + (area.width - metrics.stringWidth(text)) / 2;
        int textY = area.y + (area.height - metrics.getHeight()) / 2 + metrics.getAscent();
        pen.setColor(textColor);
        pen.drawString(text, textX, textY);
    }

    // In the colorblind mode every colored place gets the shape of its color too, and every
    // question square shows its level with one, two or three dots, so colors are never the only clue
    private void drawColorblindMarks(Graphics2D pen) {
        pen.setStroke(new BasicStroke(Math.max(1.5f, cellSize / 14f)));
        for (PlayerColor color : PlayerColor.values()) {
            // A big pale shape in the middle of the castle, between the four waiting spots
            Point corner = layout.getCastleCorner(color);
            Color pale = ColorPalette.colorFor(color);
            pen.setColor(new Color(pale.getRed(), pale.getGreen(), pale.getBlue(), 90));
            pen.fill(ColorMarks.shapeFor(color, cellX(corner.x) + 3 * cellSize, cellY(corner.y) + 3 * cellSize, cellSize * 1.4));
            // A small white shape on every square of the home path
            for (Square square : board.getHomePath(color)) {
                drawMarkInCell(pen, color, layout.getHomePathCell(color, square.getIndexInPath()), 0.5, 0.5, 0.4,
                        markLineColor(color));
            }
        }
        for (int ringNumber = 0; ringNumber < board.getRingCount(); ringNumber++) {
            for (Square square : board.getRing(ringNumber)) {
                Point cell = layout.getTrackCell(square);
                if (square.getType() == SquareType.START) {
                    drawMarkInCell(pen, square.getColor(), cell, 0.22, 0.22, 0.26, markLineColor(square.getColor()));
                } else if (square.getType() == SquareType.ARROW) {
                    drawMarkInCell(pen, square.getColor(), cell, 0.2, 0.2, 0.24, Color.DARK_GRAY);
                } else if (square.getType() == SquareType.QUESTION) {
                    drawLevelDots(pen, cell, square.getQuestionDifficulty().ordinal() + 1,
                            ColorPalette.darkColorFor(square.getQuestionDifficulty()));
                }
            }
        }
        // A small white shape in every colored triangle of the center, where the finished pieces stand
        for (PlayerColor color : PlayerColor.values()) {
            Point2D.Double spot = layout.getFinishSpot(color);
            pen.setColor(markLineColor(color));
            pen.draw(ColorMarks.shapeFor(color, boardCorner.x + spot.x * cellSize, boardCorner.y + spot.y * cellSize,
                    cellSize * 0.4));
        }
    }

    // The pale shields of the Double Blocks and the fading rings and crosses of the last change
    private void drawMarks(Graphics2D pen) {
        for (Map.Entry<Square, PlayerColor> block : (walks.isEmpty() ? blocks : oldBlocks).entrySet()) {
            drawShield(pen, layout.getTrackCell(block.getKey()), block.getValue());
        }
        int alpha = BoardMarks.alphaAt(System.currentTimeMillis() - eventMarksStart);
        if (alpha == 0 || !walks.isEmpty()) {
            return;
        }
        pen.setStroke(new BasicStroke(Math.max(2f, cellSize / 12f)));
        for (BoardMarks.EventMark mark : eventMarks) {
            Point cell = cellOf(mark.square, mark.color);
            Color color = ColorPalette.colorFor(mark.color);
            int left = cellX(cell.x);
            int top = cellY(cell.y);
            int inset = Math.max(2, cellSize / 20);
            if (mark.kind == BoardMarks.Kind.LANDED) {
                // A soft glow in the color of the piece fills the square, so it shows around the piece
                pen.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha / 2));
                pen.fillRect(left + 1, top + 1, cellSize - 1, cellSize - 1);
                pen.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
                pen.drawRect(left + inset, top + inset, cellSize - 2 * inset, cellSize - 2 * inset);
            } else {
                // A cross in the color of the piece that was sent home from here
                pen.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
                int crossInset = cellSize / 5;
                pen.drawOval(left + inset, top + inset, cellSize - 2 * inset, cellSize - 2 * inset);
                pen.drawLine(left + crossInset, top + crossInset, left + cellSize - crossInset, top + cellSize - crossInset);
                pen.drawLine(left + cellSize - crossInset, top + crossInset, left + crossInset, top + cellSize - crossInset);
            }
        }
    }

    // The square where the chosen piece would land glows softly in the color of the piece, under the
    // pieces, so the pieces and the marks stay easy to see. A dashed frame with a dark edge goes around
    // it, so it also shows on a square of the same color, in the dark look and in the colorblind mode,
    // where the dashes tell it apart from the solid ring of a piece that already landed.
    private void drawLandingPreview(Graphics2D pen) {
        previewArea = null;
        if (previewPiece == null || previewPosition == GamePiece.NOT_ON_ROUTE) {
            return;
        }
        PlayerColor color = previewPiece.getOwnerColor();
        Rectangle area;
        if (previewPosition >= board.getFinishPosition()) {
            // The finish is the colored triangle of the center, so a square around its spot glows
            Point2D.Double spot = layout.getFinishSpot(color);
            area = new Rectangle(boardCorner.x + (int) ((spot.x - 0.5) * cellSize),
                    boardCorner.y + (int) ((spot.y - 0.5) * cellSize), cellSize, cellSize);
        } else {
            Point cell = cellOf(board.getSquareOnRoute(color, previewPosition), color);
            area = new Rectangle(cellX(cell.x), cellY(cell.y), cellSize, cellSize);
        }
        Color pieceColor = ColorPalette.colorFor(color);
        pen.setColor(new Color(pieceColor.getRed(), pieceColor.getGreen(), pieceColor.getBlue(), 80));
        pen.fillRect(area.x + 1, area.y + 1, area.width - 1, area.height - 1);
        float width = Math.max(2f, cellSize / 10f);
        int inset = Math.max(2, cellSize / 12);
        Rectangle frame = new Rectangle(area.x + inset, area.y + inset, area.width - 2 * inset, area.height - 2 * inset);
        pen.setColor(new Color(30, 30, 30, 220));
        pen.setStroke(new BasicStroke(width + 2f));
        pen.draw(frame);
        float[] dashes = {Math.max(3f, cellSize / 6f), Math.max(2f, cellSize / 10f)};
        pen.setColor(Color.WHITE);
        pen.setStroke(new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dashes, 0f));
        pen.draw(frame);
        previewArea = area;
    }

    // The cell of a square, on a ring or on the home path of the given color
    private Point cellOf(Square square, PlayerColor color) {
        if (square.isOnHomePath()) {
            return layout.getHomePathCell(color, square.getIndexInPath());
        }
        return layout.getTrackCell(square);
    }

    // A shield with a flat top and a round point at the bottom, pale, so the pieces stay easy to see
    private void drawShield(Graphics2D pen, Point cell, PlayerColor owner) {
        double left = cellX(cell.x) + cellSize * 0.08;
        double top = cellY(cell.y) + cellSize * 0.06;
        double width = cellSize * 0.84;
        double height = cellSize * 0.9;
        Path2D.Double shield = new Path2D.Double();
        shield.moveTo(left, top);
        shield.lineTo(left + width, top);
        shield.lineTo(left + width, top + height * 0.45);
        shield.quadTo(left + width, top + height * 0.85, left + width / 2, top + height);
        shield.quadTo(left, top + height * 0.85, left, top + height * 0.45);
        shield.closePath();
        Color color = ColorPalette.colorFor(owner);
        pen.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 90));
        pen.fill(shield);
        // A dark edge, so the shield also shows on a square of its own color, like a start square
        pen.setColor(new Color(40, 40, 40, 160));
        pen.setStroke(new BasicStroke(Math.max(1.5f, cellSize / 16f)));
        pen.draw(shield);
    }

    // White shows well on the dark colors, the bright yellow of the colorblind mode needs dark gray
    static Color markLineColor(PlayerColor color) {
        if (color == PlayerColor.YELLOW) {
            return Color.DARK_GRAY;
        }
        return Color.WHITE;
    }

    // Draws the outline of the shape of a color inside a cell. Right, down and size are parts of the cell.
    private void drawMarkInCell(Graphics2D pen, PlayerColor color, Point cell, double right, double down, double size,
            Color lineColor) {
        pen.setColor(lineColor);
        pen.draw(ColorMarks.shapeFor(color, cellX(cell.x) + right * cellSize, cellY(cell.y) + down * cellSize,
                size * cellSize));
    }

    // One dot for an easy question, two for a medium one and three for a hard one, under the question mark
    private void drawLevelDots(Graphics2D pen, Point cell, int dots, Color dotColor) {
        int dotSize = Math.max(3, cellSize / 9);
        int gap = dotSize / 2;
        int rowWidth = dots * dotSize + (dots - 1) * gap;
        int left = cellX(cell.x) + (cellSize - rowWidth) / 2;
        int top = cellY(cell.y) + cellSize - dotSize - Math.max(2, cellSize / 14);
        pen.setColor(dotColor);
        for (int dot = 0; dot < dots; dot++) {
            pen.fillOval(left + dot * (dotSize + gap), top, dotSize, dotSize);
        }
    }

    // Turns a column or a row of the grid into a pixel position on the panel
    private int cellX(int column) {
        return boardCorner.x + column * cellSize;
    }

    private int cellY(int row) {
        return boardCorner.y + row * cellSize;
    }
}
