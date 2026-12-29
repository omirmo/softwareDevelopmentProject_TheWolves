package View;

import Model.DiceRollResult;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Draws the dice of the last roll as real cubes with dots, see DiceCube, and lets them roll for a short moment.
 *
 * The game itself rolls at once. Only the picture rolls. For about half a second the dice show
 * random faces, then they stop on the real result. The step die is white with black dots, the
 * Boost or UltraBoost die of Medium and Hard is purple with white dots, and it only shows the
 * faces it really has, 1 to 3 for Boost and 1 to 6 for UltraBoost.
 *
 * A new roll while the dice still roll jumps straight to the new result, and when the
 * animations are off in the Board tab the dice show the result right away.
 */
public class DicePanel extends JComponent {

    // How long the dice roll, and how often they show a new random face while rolling
    static final int ROLL_MILLIS = 560;
    static final int FRAME_MILLIS = 70;

    // The height of the place for the dice and the gap between them, in a window of the normal size
    private static final int HEIGHT = 52;
    private static final int DICE_GAP = 4;
    // How big the edge of a cube is, as a part of the height of the place
    private static final double CUBE_PART = 0.62;
    // The step die is warm white with dark dots, like the dice in the background picture
    static final Color STEP_DIE_COLOR = new Color(255, 253, 246);
    static final Color STEP_DOT_COLOR = new Color(35, 30, 30);
    static final Color MULTIPLIER_DIE_COLOR = new Color(106, 27, 154);
    static final int STEP_FACES = 6;

    // The roll the dice show now or roll toward. It is null before the first roll of a game.
    private DiceRollResult shownRoll;
    // The faces on the screen right now. Zero means that die is not shown.
    private int stepFace = 0;
    private int multiplierFace = 0;
    // The highest face of the multiplier die of the shown roll
    private int multiplierFaces = 0;
    private int framesLeft = 0;
    private final Random random = new Random();
    private final Timer rollTimer = new Timer(FRAME_MILLIS, event -> nextFrame());

    public DicePanel() {
        setOpaque(false);
    }

    // The place is exactly as wide as the dice that are shown, so the words start right after them
    @Override
    public Dimension getPreferredSize() {
        int height = UiScale.px(HEIGHT);
        return new Dimension(multiplierFaces > 0 ? 2 * height + UiScale.px(DICE_GAP) : height, height);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    /**
     * Shows a roll. The game screen calls this every time it refreshes, so the same roll again
     * changes nothing, and only a new roll starts the dice rolling.
     */
    public void showRoll(DiceRollResult roll) {
        if (roll == null || roll == shownRoll) {
            return;
        }
        boolean stillRolling = rollTimer.isRunning();
        shownRoll = roll;
        multiplierFaces = 0;
        if (roll.hasMultiplierDice()) {
            multiplierFaces = roll.getMultiplierDiceType().orElseThrow().getHighestFace();
        }
        // One die or two dice need another width
        revalidate();
        if (stillRolling || !BoardOptions.isAnimations()) {
            finishRolling();
            return;
        }
        framesLeft = ROLL_MILLIS / FRAME_MILLIS;
        nextFrame();
        rollTimer.restart();
    }

    // Shows new random faces, or the real result when the rolling time is over
    private void nextFrame() {
        if (framesLeft <= 0) {
            finishRolling();
            return;
        }
        framesLeft--;
        stepFace = 1 + random.nextInt(6);
        multiplierFace = 0;
        if (multiplierFaces > 0) {
            multiplierFace = 1 + random.nextInt(multiplierFaces);
        }
        repaint();
    }

    /**
     * Stops the rolling and shows the real result of the roll.
     */
    void finishRolling() {
        rollTimer.stop();
        if (shownRoll == null) {
            return;
        }
        stepFace = shownRoll.getStepDiceValue();
        multiplierFace = 0;
        if (shownRoll.hasMultiplierDice()) {
            multiplierFace = shownRoll.getMultiplierDiceValue();
        }
        repaint();
    }

    /**
     * Removes the dice before a new game starts.
     */
    public void clear() {
        rollTimer.stop();
        shownRoll = null;
        stepFace = 0;
        multiplierFace = 0;
        repaint();
    }

    boolean isRolling() {
        return rollTimer.isRunning();
    }

    int getShownStepFace() {
        return stepFace;
    }

    int getShownMultiplierFace() {
        return multiplierFace;
    }

    /**
     * Where the dots of a face are, as parts of the die from 0 to 1, like on a real die.
     */
    static List<Point2D.Double> dotsOf(int face) {
        if (face < 1 || face > 6) {
            throw new IllegalArgumentException("A die has the faces 1 to 6, not " + face + ".");
        }
        double low = 0.25;
        double middle = 0.5;
        double high = 0.75;
        List<Point2D.Double> dots = new ArrayList<>();
        // The middle dot belongs to the odd faces
        if (face % 2 == 1) {
            dots.add(new Point2D.Double(middle, middle));
        }
        // Two corners from 2 up, the other two corners from 4 up
        if (face >= 2) {
            dots.add(new Point2D.Double(low, low));
            dots.add(new Point2D.Double(high, high));
        }
        if (face >= 4) {
            dots.add(new Point2D.Double(high, low));
            dots.add(new Point2D.Double(low, high));
        }
        // The six has two more dots in the middle of the sides
        if (face == 6) {
            dots.add(new Point2D.Double(low, middle));
            dots.add(new Point2D.Double(high, middle));
        }
        return dots;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (stepFace == 0) {
            return;
        }
        Graphics2D pen = (Graphics2D) graphics;
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // A cube that is seen from its corner needs more room than its edge is long
        // The dice keep their size when the panel is higher, and stand in the middle of its height
        int height = UiScale.px(HEIGHT);
        double size = height * CUBE_PART;
        double middleY = getHeight() / 2.0 - height * 0.02;
        double middleX = height / 2.0;
        // A die that rolls also turns, so the player sees the movement
        DiceCube.Turn extra = DiceCube.Turn.NONE;
        if (isRolling()) {
            extra = DiceCube.Turn.around(1, 0.6, 0.4, (random.nextDouble() - 0.5) * 1.2);
        }
        DiceCube.draw(pen, middleX, middleY, size, DiceCube.restingOn(stepFace).then(extra), STEP_FACES,
                STEP_DIE_COLOR, STEP_DOT_COLOR);
        if (multiplierFace > 0) {
            DiceCube.draw(pen, getWidth() - middleX, middleY, size, DiceCube.restingOn(multiplierFace).then(extra),
                    multiplierFaces, MULTIPLIER_DIE_COLOR, Color.WHITE);
        }
    }
}
