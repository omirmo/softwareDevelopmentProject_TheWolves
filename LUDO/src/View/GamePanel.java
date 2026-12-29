package View;

import Model.DiceRollResult;
import Model.GameEvent;
import Model.GameEventListener;
import Model.GameSession;
import Model.Player;
import Model.Texts;
import Model.TurnPhase;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * The game screen, screen S3 of the SRS and of our prototype.
 *
 * The board fills the left side. The card on the right shows whose turn it is and what to do
 * next, the game time, both dice of the last roll with the steps they give, the Roll dice button,
 * the list of players, short messages and a short legend of the squares. This panel only shows
 * things. The controller tells it when to refresh.
 *
 * The panel is also an observer of the game. It hears every event of the game and adds the
 * message of the event to the list of messages, so the players can follow every step.
 */
public class GamePanel extends JPanel implements GameEventListener {

    // Old messages are dropped after this many, so a long game does not fill the memory
    private static final int MAX_MESSAGE_LINES = 200;
    // How long the roll button rests after a roll that passed the turn to the next player
    public static final int ROLL_REST_MILLIS = 600;
    // The name of the action of the Space key in the action map of the panel
    static final String ROLL_KEY_ACTION = "rollDice";
    // The keys 1 to 4 choose a piece, their actions are named choosePiece1 to choosePiece4
    static final String PIECE_KEY_ACTION = "choosePiece";
    // The widths of the side card and of the texts in it, in a window of the normal size
    private static final int SIDE_WIDTH = 366;
    private static final int ACTION_WIDTH = 180;
    private static final int DICE_TEXT_WIDTH = 176;
    // The names of the two cards in the box of the dice
    private static final String NOT_ROLLED_CARD = "notRolled";
    private static final String ROLLED_CARD = "rolled";

    private final BoardPanel boardPanel = new BoardPanel();
    private final AvatarView turnAvatar = new AvatarView(Avatars.TURN_SIZE);
    private final FittingLabel turnLabel = new FittingLabel();
    // What the player does next. A long line goes on under itself, so the place for it is two lines high.
    private final NoteText nextActionText = new NoteText(" ", Shade.MUTED, ACTION_WIDTH);
    private final JLabel clockLabel = new ShadeLabel("00:00:00", Shade.TEXT);
    // The box of the dice shows one of two cards, the text before the first roll or the dice of the last roll
    private final CardLayout diceCards = new CardLayout();
    private final JPanel diceArea = new JPanel(diceCards);
    // The dice of the last roll as cubes. They leave this place while they are thrown onto the board.
    private final DicePanel dicePanel = new DicePanel();
    // The last roll that was shown, null before the first roll of a game
    private DiceRollResult shownRoll;
    private final NoteText diceText = new NoteText(" ", Shade.TEXT, DICE_TEXT_WIDTH);
    private final NoteText stepsText = new NoteText(" ", Shade.MUTED, DICE_TEXT_WIDTH);
    private final JButton rollDiceButton = ButtonLook.style(new JButton(Texts.get("gp.roll")),
            ButtonLook.Kind.IMPORTANT, LineIcon.Sign.DIE);
    // A short line under the button that tells the players about the keys
    private final JLabel keysHintLabel = new ShadeLabel(Texts.get("board.keysHint"), Shade.MUTED);
    // Hears the number of the piece the player chose with a key
    private IntConsumer pieceKeyListener;
    private final JTextArea messageArea = createMessageArea();
    private final JScrollPane messageScroll = new ClearScroll(messageArea, false);
    private final PlayersList playersList = new PlayersList();
    private final JButton exitGameButton = ButtonLook.style(new JButton(Texts.get("gp.exit")),
            ButtonLook.Kind.DANGER, LineIcon.Sign.EXIT);
    private final JButton settingsButton = ButtonLook.style(new JButton(Texts.get("settings.button")),
            ButtonLook.Kind.NORMAL, LineIcon.Sign.GEAR);
    // Opens the rules in the middle of the game, next to the list of the squares
    private final JButton rulesButton = ButtonLook.style(new JButton(Texts.get("gp.rules")),
            ButtonLook.Kind.NORMAL, LineIcon.Sign.QUESTION);
    private final ThemeSwitch themeSwitch = new ThemeSwitch();
    // Silences the music and the sounds with one click, see MuteButton
    private final MuteButton muteButton = new MuteButton();
    // What has to happen when the dice and the pieces stand still, in this order, see whenStill
    private final Deque<Runnable> waitingSteps = new ArrayDeque<>();
    // Messages of the game that wait for the end of the movement, so they do not tell the result too early
    private final List<String> waitingMessages = new ArrayList<>();
    // True when the game shown now waits for a roll
    private boolean waitingForRoll = false;
    // Gives the roll button back when the short rest is over
    private final Timer rollRestTimer = new Timer(ROLL_REST_MILLIS, event -> rollDiceButton.setEnabled(waitingForRoll));

    public GamePanel() {
        super(new BorderLayout(0, 0));
        // The rest happens once after each passed turn and does not repeat by itself
        rollRestTimer.setRepeats(false);
        boardPanel.setStillListener(this::continueAfterMovement);
        setBorder(new Padding(2, 4, 2, 4));
        add(boardPanel, BorderLayout.CENTER);
        add(createSideCard(), BorderLayout.LINE_END);
        setUpKeys();
    }

    // Space rolls the dice, the same as a click on the Roll dice button, and the keys 1 to 4, on the
    // top row or on the number pad, choose that piece of the current player. The keys belong to the
    // window of the game, so they work wherever the focus is in it. A popup, like a question, is a
    // window of its own, so while it is open the keys of the game do nothing.
    private void setUpKeys() {
        InputMap keys = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actions = getActionMap();
        keys.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), ROLL_KEY_ACTION);
        actions.put(ROLL_KEY_ACTION, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                rollByKey();
            }
        });
        for (int number = 1; number <= Player.PIECES_PER_PLAYER; number++) {
            final int pieceNumber = number;
            String actionName = PIECE_KEY_ACTION + number;
            keys.put(KeyStroke.getKeyStroke(KeyEvent.VK_0 + number, 0), actionName);
            keys.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0 + number, 0), actionName);
            actions.put(actionName, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    chooseByKey(pieceNumber);
                }
            });
        }
        // The game screen itself takes the focus, so the window always has a place for the keys.
        // The buttons never take it, because Space would press the button with the focus instead,
        // for example the Exit game button.
        setFocusable(true);
        rollDiceButton.setFocusable(false);
        settingsButton.setFocusable(false);
        muteButton.setFocusable(false);
        exitGameButton.setFocusable(false);
        rulesButton.setFocusable(false);
        themeSwitch.setFocusable(false);
        // The button that opened the game is hidden now and lost the focus, so the game screen
        // takes it as soon as it shows, and the very first Space of the game works too
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                requestFocusInWindow();
            }
        });
    }

    // The key works only when the button would work, so the short rest after a passed turn holds
    // the key too, and it waits while the dice or a piece still move
    void rollByKey() {
        if (rollDiceButton.isEnabled() && !isBusy()) {
            rollDiceButton.doClick(0);
        }
    }

    // The controller decides if the piece may move, the same way as for a click. The key only waits
    // while the dice or a piece still move on the board.
    void chooseByKey(int pieceNumber) {
        if (pieceKeyListener != null && !isBusy()) {
            pieceKeyListener.accept(pieceNumber);
        }
    }

    /**
     * The listener gets the number of the piece, 1 to 4, that the player chose with a key.
     */
    public void addPieceKeyListener(IntConsumer listener) {
        this.pieceKeyListener = listener;
    }

    // The card next to the board. Its top and its buttons always stay in sight, and the part between
    // them can be scrolled when the window is low or the text is large.
    private JPanel createSideCard() {
        CardPanel card = new CardPanel(new BorderLayout(0, 0), 12);
        card.setPreferredSize(new Dimension(SIDE_WIDTH, 600));
        card.add(createTop(), BorderLayout.NORTH);
        card.add(createMiddle(), BorderLayout.CENTER);
        card.add(createBottom(), BorderLayout.SOUTH);
        return card;
    }

    // Whose turn it is, the time and the dice
    private JPanel createTop() {
        turnLabel.setFont(turnLabel.getFont().deriveFont(Font.BOLD, 20f));
        nextActionText.setFont(nextActionText.getFont().deriveFont(12f));
        JPanel words = new JPanel();
        words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
        words.setBorder(new Padding(0, 8, 0, 6));
        words.add(leading(turnLabel));
        words.add(leading(nextActionText));

        themeSwitch.setPreferredSize(new Dimension(70, 32));
        themeSwitch.setMinimumSize(new Dimension(70, 32));
        themeSwitch.setMaximumSize(new Dimension(70, 32));
        JPanel turn = new JPanel(new BorderLayout());
        // The place for two lines under the name is always free, so the card does not jump between turns
        turn.setPreferredSize(new Dimension(SIDE_WIDTH - 44, 60));
        turn.add(atTheTop(turnAvatar), BorderLayout.LINE_START);
        turn.add(words, BorderLayout.CENTER);
        turn.add(atTheTop(themeSwitch), BorderLayout.LINE_END);

        JPanel clock = new JPanel(new BorderLayout());
        clock.setBorder(new Padding(0, 0, 6, 0));
        clock.add(new ShadeLabel(Texts.get("gp.timeTitle"), Shade.TEXT), BorderLayout.LINE_START);
        clockLabel.setFont(clockLabel.getFont().deriveFont(Font.BOLD));
        clock.add(clockLabel, BorderLayout.LINE_END);

        JPanel top = new JPanel(new BorderLayout());
        top.add(turn, BorderLayout.NORTH);
        top.add(clock, BorderLayout.CENTER);
        top.add(createDiceBox(), BorderLayout.SOUTH);
        return top;
    }

    // The soft box with the dice of the last roll and the button that rolls them
    private JPanel createDiceBox() {
        JPanel texts = new JPanel();
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        diceText.setFont(diceText.getFont().deriveFont(Font.BOLD, 12f));
        stepsText.setFont(stepsText.getFont().deriveFont(12f));
        // The glue above and under the words keeps them in the middle of the height
        texts.add(Box.createVerticalGlue());
        texts.add(leading(diceText));
        texts.add(leading(stepsText));
        texts.add(Box.createVerticalGlue());
        // The words get all the room that is left beside the dice, so they never move under them, where
        // the button would hide them. A long line goes on in the next line.
        JPanel rolled = new JPanel(new BorderLayout(10, 0));
        rolled.add(dicePanel, BorderLayout.LINE_START);
        rolled.add(texts, BorderLayout.CENTER);
        JLabel notRolled = new ShadeLabel(Texts.get("gp.notRolled"), Shade.TEXT);
        notRolled.setHorizontalAlignment(JLabel.CENTER);
        diceArea.setPreferredSize(new Dimension(280, 70));
        diceArea.add(notRolled, NOT_ROLLED_CARD);
        diceArea.add(rolled, ROLLED_CARD);

        rollDiceButton.setFont(rollDiceButton.getFont().deriveFont(Font.BOLD, 16f));
        rollDiceButton.setPreferredSize(new Dimension(280, 40));
        keysHintLabel.setFont(keysHintLabel.getFont().deriveFont(11f));
        keysHintLabel.setHorizontalAlignment(JLabel.CENTER);
        keysHintLabel.setBorder(new Padding(4, 0, 0, 0));

        JPanel box = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                FieldLook.paintBox(graphics, this, false);
            }
        };
        box.setBorder(new Padding(6, 12, 6, 12));
        box.add(diceArea, BorderLayout.NORTH);
        box.add(rollDiceButton, BorderLayout.CENTER);
        box.add(keysHintLabel, BorderLayout.SOUTH);
        return box;
    }

    // The players, the messages and the list of the special squares
    private JComponent createMiddle() {
        messageScroll.setPreferredSize(new Dimension(280, 52));
        JPanel messages = new JPanel(new BorderLayout());
        messages.add(title("gp.messages"), BorderLayout.NORTH);
        messages.add(messageScroll, BorderLayout.CENTER);
        // The legend helps players who do not know the special squares yet, see FR UI 4
        JPanel squares = new JPanel(new BorderLayout());
        rulesButton.setBorder(new Padding(3, 9, 3, 9));
        rulesButton.setFont(rulesButton.getFont().deriveFont(Font.BOLD, 12f));
        rulesButton.setIconTextGap(5);
        JPanel squaresTop = new JPanel(new BorderLayout());
        squaresTop.add(title("gp.squares"), BorderLayout.LINE_START);
        squaresTop.add(rulesButton, BorderLayout.LINE_END);
        squares.add(squaresTop, BorderLayout.NORTH);
        squares.add(new SquaresLegend(), BorderLayout.CENTER);
        JPanel players = new JPanel(new BorderLayout());
        players.add(title("gp.players"), BorderLayout.NORTH);
        players.add(playersList, BorderLayout.CENTER);

        JPanel middle = new MiddlePart();
        middle.setBorder(new Padding(0, 0, 4, 0));
        middle.add(players, BorderLayout.NORTH);
        // The messages get all the room that is left
        middle.add(messages, BorderLayout.CENTER);
        middle.add(squares, BorderLayout.SOUTH);
        return new ClearScroll(middle, false);
    }

    /**
     * The part of the card that can be scrolled up and down. It is always as wide as the card, so a
     * long name never pushes it out, and it is never lower than its place, so the messages fill it.
     */
    private static final class MiddlePart extends JPanel implements Scrollable {

        private static final long serialVersionUID = 1L;

        MiddlePart() {
            super(new BorderLayout());
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent().getHeight() > getPreferredSize().height;
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return visible.height;
        }
    }

    // The settings, the sound and the exit side by side at the bottom of the card
    private JPanel createBottom() {
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setBorder(new Padding(8, 0, 0, 0));
        for (JButton button : new JButton[] {settingsButton, muteButton, exitGameButton}) {
            button.setBorder(new Padding(7, 8, 7, 8));
            button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
            button.setIconTextGap(5);
        }
        JPanel middle = new JPanel(new GridBagLayout());
        middle.add(muteButton);
        buttons.add(settingsButton, BorderLayout.LINE_START);
        buttons.add(middle, BorderLayout.CENTER);
        buttons.add(exitGameButton, BorderLayout.LINE_END);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(CardPanel.newLine(), BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);
        return bottom;
    }

    // The bold name of a part of the card
    private static JLabel title(String textKey) {
        JLabel title = new ShadeLabel(Texts.get(textKey), Shade.TEXT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        title.setBorder(new Padding(5, 0, 2, 0));
        return title;
    }

    // Keeps a part at the top of its place, also when the place is higher than the part
    private static JPanel atTheTop(JComponent part) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(part, BorderLayout.NORTH);
        return holder;
    }

    // A JLabel cannot wrap long text onto a second line, so the messages are a read only text area
    private static JTextArea createMessageArea() {
        JTextArea textArea = new JTextArea() {
            private static final long serialVersionUID = 1L;

            // The color is asked at every paint, so it follows a change between light and dark
            @Override
            public Color getForeground() {
                return Shade.MUTED.get();
            }
        };
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFocusable(false);
        textArea.setOpaque(false);
        textArea.setBorder(new Padding(0, 0, NoteText.UNDER_LAST_LINE, 0));
        textArea.setFont(textArea.getFont().deriveFont(12f));
        return textArea;
    }

    // BoxLayout lines components up by their alignment value, so every item gets the same one.
    // In Hebrew and Arabic the items start on the right side of the card instead.
    private static JComponent leading(JComponent component) {
        component.setAlignmentX(Texts.isRightToLeft() ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
        return component;
    }

    /**
     * The line with the name of the player. A long name gets smaller letters, so it is never cut.
     */
    private static final class FittingLabel extends JLabel {

        private static final long serialVersionUID = 1L;
        private static final float SMALLEST_FONT = 9f;

        FittingLabel() {
            super(" ");
        }

        @Override
        public Color getForeground() {
            return Shade.TEXT.get();
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(0, super.getMinimumSize().height);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Short.MAX_VALUE, super.getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Font font = getFont();
            while (font.getSize2D() > SMALLEST_FONT && getFontMetrics(font).stringWidth(getText()) > getWidth()) {
                font = font.deriveFont(font.getSize2D() - 0.5f);
            }
            FontMetrics metrics = getFontMetrics(font);
            boolean fromLeft = getComponentOrientation().isLeftToRight();
            int x = fromLeft ? 0 : getWidth() - metrics.stringWidth(getText());
            pen.setFont(font);
            pen.setColor(getForeground());
            pen.drawString(getText(), x, (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
            pen.dispose();
        }
    }

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    /**
     * Shows only the movement of the last action. The dice are thrown and the pieces walk, and
     * everything else on the card stays as it was, so it is still the turn of the same player. The
     * controller calls showGameState when the movement is over, and only then the turn passes.
     */
    public void showMovement(GameSession game) {
        rollDiceButton.setEnabled(false);
        boardPanel.clearLandingPreview();
        boardPanel.setHighlightedPieces(List.of());
        if (game.getLastRoll() != null) {
            showRoll(game.getLastRoll());
        }
        boardPanel.showBoard(game.getBoard(), game.getPlayers());
    }

    /**
     * Does this step when the dice and the pieces stand still. When nothing moves, for example when the
     * animations are off, it happens at once. Steps that wait are done in the order they came.
     */
    public void whenStill(Runnable step) {
        if (isBusy()) {
            waitingSteps.add(step);
        } else {
            step.run();
        }
    }

    /**
     * True while something moves on the board or a step still waits for the end of the movement.
     * The players cannot roll or choose a piece in this time.
     */
    public boolean isBusy() {
        return boardPanel.isMoving() || !waitingSteps.isEmpty();
    }

    // Everything on the board stands still. The result of the dice shows on the card, and the waiting
    // steps go on. They run after the timer finished its own work, because a step can open a popup, and
    // a timer that waits for a popup could not move the next piece.
    private void continueAfterMovement() {
        showDiceResult();
        if (!waitingSteps.isEmpty()) {
            SwingUtilities.invokeLater(this::doWaitingSteps);
        }
    }

    // A step can start a new movement, for example a wrong answer that moves a piece back. Then the
    // steps that are left wait again until this movement is over too.
    void doWaitingSteps() {
        while (!waitingSteps.isEmpty() && !boardPanel.isMoving()) {
            waitingSteps.remove().run();
        }
    }

    /**
     * Shows the current state of the game. The view only reads from the game here,
     * it never changes it.
     */
    public void showGameState(GameSession game) {
        showWaitingMessages();
        Player currentPlayer = game.getCurrentPlayer();
        turnLabel.setText(Texts.get("gp.turn", currentPlayer.getNickname()));
        turnAvatar.showAvatar(currentPlayer.getAvatarNumber());
        // After the end nobody has a turn any more
        if (game.isGameOver()) {
            turnLabel.setText(Texts.get("gp.gameOver"));
            turnAvatar.showAvatar(0);
        }

        waitingForRoll = game.getTurnPhase() == TurnPhase.WAITING_FOR_ROLL;
        if (waitingForRoll) {
            nextActionText.setText(Texts.get("gp.doRoll"));
        } else if (game.getTurnPhase() == TurnPhase.WAITING_FOR_ANSWER) {
            nextActionText.setText(Texts.get("gp.doAnswer"));
        } else if (game.getTurnPhase() == TurnPhase.WAITING_FOR_OPPONENT_PIECE) {
            nextActionText.setText(Texts.get("gp.doOpponent"));
        } else if (game.isGameOver()) {
            nextActionText.setText(Texts.get("gp.isOver"));
        } else {
            nextActionText.setText(Texts.get("gp.doPiece"));
        }
        // During the short rest the button stays off, the timer gives it back
        rollDiceButton.setEnabled(waitingForRoll && !rollRestTimer.isRunning());

        DiceRollResult lastRoll = game.getLastRoll();
        if (lastRoll != null) {
            showRoll(lastRoll);
        }

        playersList.showPlayers(game);

        // A preview of the last state is old now, the game shows it again for the piece under the mouse
        boardPanel.clearLandingPreview();
        boardPanel.showBoard(game.getBoard(), game.getPlayers());
        boardPanel.setHighlightedPieces(game.getLegalPieces());
        boardPanel.reportHoverAgain();
        // The keys need the focus inside the game window
        requestFocusInWindow();
    }

    // A new roll throws the dice onto the board, and its result shows on the card when they stop.
    // The screen shows the same roll again after every click, and that changes nothing.
    private void showRoll(DiceRollResult roll) {
        if (roll == shownRoll) {
            return;
        }
        shownRoll = roll;
        boardPanel.throwDice(roll);
        diceCards.show(diceArea, ROLLED_CARD);
        if (boardPanel.isMoving()) {
            dicePanel.clear();
            diceText.setText(" ");
            stepsText.setText(" ");
        } else {
            showDiceResult();
        }
    }

    // Shows every die of the last roll and the steps it gives, as FR DICE 10 asks
    private void showDiceResult() {
        if (shownRoll == null) {
            return;
        }
        dicePanel.showRoll(shownRoll);
        if (shownRoll.hasMultiplierDice()) {
            diceText.setText(Texts.get("gp.stepMulti", shownRoll.getStepDiceValue(),
                    shownRoll.getMultiplierDiceType().orElseThrow().getDisplayName(), shownRoll.getMultiplierDiceValue()));
            stepsText.setText(Texts.get("gp.stepsMulti", shownRoll.getStepsForPieceOnBoard(), shownRoll.getStepDiceValue()));
        } else {
            diceText.setText(Texts.get("gp.step", shownRoll.getStepDiceValue()));
            stepsText.setText(Texts.get("gp.steps", shownRoll.getStepDiceValue()));
        }
    }

    public void showClock(String elapsedTime) {
        clockLabel.setText(elapsedTime);
    }

    /**
     * Adds a message at the bottom of the message list and scrolls down to it.
     */
    public void showMessage(String message) {
        if (messageArea.getLineCount() > MAX_MESSAGE_LINES) {
            messageArea.setText("");
        }
        if (!messageArea.getText().isEmpty()) {
            messageArea.append("\n");
        }
        messageArea.append(message);
        messageArea.setCaretPosition(messageArea.getDocument().getLength());
    }

    /**
     * Called by the game for every event. The view only keeps the message, it changes nothing in the
     * game. The message shows together with the new state, after the dice and the pieces stopped.
     */
    @Override
    public void onGameEvent(GameEvent event) {
        waitingMessages.add(event.getMessage());
    }

    private void showWaitingMessages() {
        for (String message : waitingMessages) {
            showMessage(message);
        }
        waitingMessages.clear();
    }

    /**
     * Turns the roll button off for a short moment. When a roll has no move, the turn passes at
     * once, and a fast second click on the same button would roll for the next player before
     * that player even saw that it is their turn. The short rest stops that second click.
     */
    public void restRollButton() {
        rollDiceButton.setEnabled(false);
        rollRestTimer.restart();
    }

    /**
     * Clears what an earlier game left on the screen, before a new game starts.
     */
    public void clearForNewGame() {
        // A rest left from the last game must not keep the button off in the new game
        rollRestTimer.stop();
        shownRoll = null;
        waitingSteps.clear();
        waitingMessages.clear();
        boardPanel.stopDice();
        dicePanel.clear();
        diceCards.show(diceArea, NOT_ROLLED_CARD);
        messageArea.setText("");
        clockLabel.setText("00:00:00");
    }

    public void addRollDiceListener(ActionListener listener) {
        rollDiceButton.addActionListener(listener);
    }

    // The settings window and the question before leaving open only when nothing moves, so a popup of
    // the game never opens on top of them
    public void addSettingsListener(ActionListener listener) {
        settingsButton.addActionListener(event -> whenStill(() -> listener.actionPerformed(event)));
    }

    public void addRulesListener(ActionListener listener) {
        rulesButton.addActionListener(event -> whenStill(() -> listener.actionPerformed(event)));
    }

    public void addExitGameListener(ActionListener listener) {
        exitGameButton.addActionListener(event -> whenStill(() -> listener.actionPerformed(event)));
    }
}
