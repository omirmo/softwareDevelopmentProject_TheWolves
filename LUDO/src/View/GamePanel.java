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
import javax.swing.BorderFactory;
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
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.util.function.IntConsumer;

/**
 * The game screen, screen S3 of the SRS and of our prototype.
 *
 * The board fills the left side. The column on the right shows whose turn it is and what
 * to do next, the game time, both dice of the last roll with the steps they give, the Roll
 * dice button, short messages, the list of players and a short legend of the squares. This panel only shows things. The controller tells it when to refresh.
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


    private final BoardPanel boardPanel = new BoardPanel();
    private final JLabel turnLabel = new JLabel(" ");
    private final JLabel nextActionLabel = new JLabel(" ");
    private final JLabel clockLabel = new JLabel(Texts.get("gp.clock", "00:00:00"));
    private final JLabel diceLabel = new JLabel(Texts.get("gp.notRolled"));
    // The dice drawn with their dots, they roll for a moment after every roll
    private final DicePanel dicePanel = new DicePanel();
    private final JLabel stepsLabel = new JLabel(" ");
    private final JButton rollDiceButton = new JButton(Texts.get("gp.roll"));
    // A short line under the button that tells the players about the keys
    private final JLabel keysHintLabel = new JLabel(Texts.get("board.keysHint"));
    // Hears the number of the piece the player chose with a key
    private IntConsumer pieceKeyListener;
    // A JLabel cannot wrap long text onto a second line, so we use read only text areas instead
    private final JTextArea messageArea = createTextArea(8);
    private final JScrollPane messageScroll = new JScrollPane(messageArea);
    private final JTextArea playersArea = createTextArea(4);
    private final JTextArea legendArea = createTextArea(4);
    private final JButton exitGameButton = new JButton(Texts.get("gp.exit"));
    private final JButton settingsButton = new JButton(Texts.get("settings.button"));
    // Silences the music and the sounds with one click, see MuteButton
    private final MuteButton muteButton = new MuteButton();
    // True when the game shown now waits for a roll
    private boolean waitingForRoll = false;
    // Gives the roll button back when the short rest is over
    private final Timer rollRestTimer = new Timer(ROLL_REST_MILLIS, event -> rollDiceButton.setEnabled(waitingForRoll));

    public GamePanel() {
        super(new BorderLayout(10, 10));
        // The rest happens once after each passed turn and does not repeat by itself
        rollRestTimer.setRepeats(false);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(boardPanel, BorderLayout.CENTER);
        add(createSideColumn(), BorderLayout.LINE_END);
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
    // the key too, and it waits while a piece still walks on the board
    void rollByKey() {
        if (rollDiceButton.isEnabled() && !boardPanel.isWalking()) {
            rollDiceButton.doClick(0);
        }
    }

    // The controller decides if the piece may move, the same way as for a click. The key only waits
    // while a piece still walks on the board.
    void chooseByKey(int pieceNumber) {
        if (pieceKeyListener != null && !boardPanel.isWalking()) {
            pieceKeyListener.accept(pieceNumber);
        }
    }

    /**
     * The listener gets the number of the piece, 1 to 4, that the player chose with a key.
     */
    public void addPieceKeyListener(IntConsumer listener) {
        this.pieceKeyListener = listener;
    }

    private JPanel createSideColumn() {
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setPreferredSize(new Dimension(300, 600));

        turnLabel.setFont(turnLabel.getFont().deriveFont(Font.BOLD, 20f));
        diceLabel.setFont(diceLabel.getFont().deriveFont(Font.BOLD, 16f));
        rollDiceButton.setFont(rollDiceButton.getFont().deriveFont(Font.BOLD, 16f));

        column.add(leftAligned(turnLabel));
        column.add(leftAligned(nextActionLabel));
        column.add(Box.createVerticalStrut(10));
        column.add(leftAligned(clockLabel));
        column.add(Box.createVerticalStrut(20));
        column.add(leftAligned(dicePanel));
        column.add(leftAligned(diceLabel));
        column.add(leftAligned(stepsLabel));
        column.add(Box.createVerticalStrut(8));
        column.add(leftAligned(rollDiceButton));
        column.add(leftAligned(keysHintLabel));
        column.add(Box.createVerticalStrut(20));
        column.add(leftAligned(new JLabel(Texts.get("gp.messages"))));
        messageScroll.setPreferredSize(new Dimension(300, 190));
        messageScroll.setMaximumSize(new Dimension(300, 190));
        column.add(leftAligned(messageScroll));
        column.add(Box.createVerticalStrut(10));
        column.add(leftAligned(new JLabel(Texts.get("gp.players"))));
        column.add(leftAligned(playersArea));
        column.add(Box.createVerticalStrut(10));
        column.add(leftAligned(new JLabel(Texts.get("gp.squares"))));
        // The legend helps players who do not know the special squares yet, see FR UI 4
        legendArea.setText(Texts.get("gp.legend1") + "\n" + Texts.get("gp.legend2") + "\n"
                + Texts.get("gp.legend3") + "\n" + Texts.get("gp.legend4"));
        column.add(leftAligned(legendArea));
        column.add(Box.createVerticalGlue());
        // The settings and the exit sit side by side at the bottom of the column
        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        bottomButtons.add(settingsButton);
        bottomButtons.add(Box.createHorizontalStrut(10));
        bottomButtons.add(muteButton);
        bottomButtons.add(Box.createHorizontalStrut(10));
        bottomButtons.add(exitGameButton);
        column.add(leftAligned(bottomButtons));
        return column;
    }

    private static JTextArea createTextArea(int rows) {
        JTextArea textArea = new JTextArea(rows, 22);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFocusable(false);
        textArea.setMaximumSize(new Dimension(300, rows * 22));
        // The usual font of a text area gives every letter the same width, which breaks the joined
        // Arabic letters apart, so Hebrew and Arabic use the normal font of the screens
        if (Texts.isRightToLeft()) {
            textArea.setFont(new Font(Font.DIALOG, Font.PLAIN, textArea.getFont().getSize()));
        }
        return textArea;
    }

    // BoxLayout lines components up by their alignment value, so every item gets the same one.
    // In Hebrew and Arabic the items start on the right side of the column instead.
    private static Component leftAligned(JComponent component) {
        component.setAlignmentX(Texts.isRightToLeft() ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
        return component;
    }

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    /**
     * Shows the current state of the game. The view only reads from the game here,
     * it never changes it.
     */
    public void showGameState(GameSession game) {
        Player currentPlayer = game.getCurrentPlayer();
        turnLabel.setText(Texts.get("gp.turn", currentPlayer.getNickname()));
        turnLabel.setForeground(ColorPalette.colorFor(currentPlayer.getColor()));
        // The avatar of the player stands before the name, and after the end nobody has one
        Avatars.showOn(turnLabel, game.isGameOver() ? null : currentPlayer);
        // After the end nobody has a turn any more
        if (game.isGameOver()) {
            turnLabel.setText(Texts.get("gp.gameOver"));
            turnLabel.setForeground(Color.BLACK);
        }
        // The game over text takes the text color of the look, so it is also readable in the dark look
        if (game.isGameOver()) {
            turnLabel.setForeground(Look.colors().getText());
        }

        waitingForRoll = game.getTurnPhase() == TurnPhase.WAITING_FOR_ROLL;
        if (waitingForRoll) {
            nextActionLabel.setText(Texts.get("gp.doRoll"));
        } else if (game.getTurnPhase() == TurnPhase.WAITING_FOR_ANSWER) {
            nextActionLabel.setText(Texts.get("gp.doAnswer"));
        } else if (game.getTurnPhase() == TurnPhase.WAITING_FOR_OPPONENT_PIECE) {
            nextActionLabel.setText(Texts.get("gp.doOpponent"));
        } else if (game.isGameOver()) {
            nextActionLabel.setText(Texts.get("gp.isOver"));
        } else {
            nextActionLabel.setText(Texts.get("gp.doPiece"));
        }
        // During the short rest the button stays off, the timer gives it back
        rollDiceButton.setEnabled(waitingForRoll && !rollRestTimer.isRunning());

        DiceRollResult lastRoll = game.getLastRoll();
        if (lastRoll != null) {
            showRoll(lastRoll);
        }

        StringBuilder playersText = new StringBuilder();
        for (Player player : game.getPlayers()) {
            playersText.append(Texts.get("gp.playerLine", player.getNickname(), player.getColor().getDisplayName(),
                    player.countFinishedPieces(), Player.PIECES_PER_PLAYER));
            if (player.missesNextTurn()) {
                playersText.append(Texts.get("gp.missesNext"));
            }
            // A player who finished shows the place, counted from 1
            int place = game.getRanking().indexOf(player) + 1;
            if (place > 0) {
                playersText.append(Texts.get("gp.place", place));
            }
            playersText.append("\n");
        }
        playersArea.setText(playersText.toString());

        // A preview of the last state is old now, the game shows it again for the piece under the mouse
        boardPanel.clearLandingPreview();
        boardPanel.showBoard(game.getBoard(), game.getPlayers());
        boardPanel.setHighlightedPieces(game.getLegalPieces());
        boardPanel.reportHoverAgain();
        // The keys need the focus inside the game window
        requestFocusInWindow();
    }

    // Shows every die of the roll and the steps it gives, as FR DICE 10 asks
    private void showRoll(DiceRollResult roll) {
        dicePanel.showRoll(roll);
        if (roll.hasMultiplierDice()) {
            diceLabel.setText(Texts.get("gp.stepMulti", roll.getStepDiceValue(),
                    roll.getMultiplierDiceType().orElseThrow().getDisplayName(), roll.getMultiplierDiceValue()));
            stepsLabel.setText(Texts.get("gp.stepsMulti", roll.getStepsForPieceOnBoard(), roll.getStepDiceValue()));
        } else {
            diceLabel.setText(Texts.get("gp.step", roll.getStepDiceValue()));
            stepsLabel.setText(Texts.get("gp.steps", roll.getStepDiceValue()));
        }
    }

    public void showClock(String elapsedTime) {
        clockLabel.setText(Texts.get("gp.clock", elapsedTime));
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
     * Called by the game for every event. The view only writes the message, it changes nothing in the game.
     */
    @Override
    public void onGameEvent(GameEvent event) {
        showMessage(event.getMessage());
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
        dicePanel.clear();
        diceLabel.setText(Texts.get("gp.notRolled"));
        stepsLabel.setText(" ");
        messageArea.setText("");
        clockLabel.setText(Texts.get("gp.clock", "00:00:00"));
    }

    public void addRollDiceListener(ActionListener listener) {
        rollDiceButton.addActionListener(listener);
    }

    public void addSettingsListener(ActionListener listener) {
        settingsButton.addActionListener(listener);
    }

    public void addExitGameListener(ActionListener listener) {
        exitGameButton.addActionListener(listener);
    }
}
