package View;

import Model.DiceRollResult;
import Model.GameEvent;
import Model.GameEventListener;
import Model.GameSession;
import Model.Player;
import Model.TurnPhase;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;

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


    private final BoardPanel boardPanel = new BoardPanel();
    private final JLabel turnLabel = new JLabel(" ");
    private final JLabel nextActionLabel = new JLabel(" ");
    private final JLabel clockLabel = new JLabel("Game time 00:00:00");
    private final JLabel diceLabel = new JLabel("Dice not rolled yet");
    private final JLabel stepsLabel = new JLabel(" ");
    private final JButton rollDiceButton = new JButton("ROLL DICE");
    // A JLabel cannot wrap long text onto a second line, so we use read only text areas instead
    private final JTextArea messageArea = createTextArea(8);
    private final JScrollPane messageScroll = new JScrollPane(messageArea);
    private final JTextArea playersArea = createTextArea(4);
    private final JTextArea legendArea = createTextArea(4);
    private final JButton exitGameButton = new JButton("Exit game");

    public GamePanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(boardPanel, BorderLayout.CENTER);
        add(createSideColumn(), BorderLayout.EAST);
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
        column.add(leftAligned(diceLabel));
        column.add(leftAligned(stepsLabel));
        column.add(Box.createVerticalStrut(8));
        column.add(leftAligned(rollDiceButton));
        column.add(Box.createVerticalStrut(20));
        column.add(leftAligned(new JLabel("Messages")));
        messageScroll.setPreferredSize(new Dimension(300, 190));
        messageScroll.setMaximumSize(new Dimension(300, 190));
        column.add(leftAligned(messageScroll));
        column.add(Box.createVerticalStrut(10));
        column.add(leftAligned(new JLabel("Players")));
        column.add(leftAligned(playersArea));
        column.add(Box.createVerticalStrut(10));
        column.add(leftAligned(new JLabel("Squares")));
        // The legend helps players who do not know the special squares yet, see FR UI 4
        legendArea.setText("# start square, star is a safe square\n"
                + "? question, green easy, yellow medium, red hard\n"
                + "Purple gift is a surprise square\n"
                + "Your own arrow leads to the next inner ring");
        column.add(leftAligned(legendArea));
        column.add(Box.createVerticalGlue());
        column.add(leftAligned(exitGameButton));
        return column;
    }

    private static JTextArea createTextArea(int rows) {
        JTextArea textArea = new JTextArea(rows, 22);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFocusable(false);
        textArea.setMaximumSize(new Dimension(300, rows * 22));
        return textArea;
    }

    // BoxLayout lines components up by their alignment value, so every item gets the same one
    private static Component leftAligned(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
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
        // The mark keeps a Hebrew nickname from turning the English words around
        turnLabel.setText(TextDirection.leftToRight(currentPlayer.getNickname() + "'s turn"));
        turnLabel.setForeground(ColorPalette.colorFor(currentPlayer.getColor()));
        // After the end nobody has a turn any more
        if (game.isGameOver()) {
            turnLabel.setText("Game over");
            turnLabel.setForeground(Color.BLACK);
        }

        boolean waitingForRoll = game.getTurnPhase() == TurnPhase.WAITING_FOR_ROLL;
        if (waitingForRoll) {
            nextActionLabel.setText("Roll the dice");
        } else if (game.getTurnPhase() == TurnPhase.WAITING_FOR_ANSWER) {
            nextActionLabel.setText("Answer the question");
        } else if (game.getTurnPhase() == TurnPhase.WAITING_FOR_OPPONENT_PIECE) {
            nextActionLabel.setText("Click a piece of another player with a black ring");
        } else if (game.isGameOver()) {
            nextActionLabel.setText("The game is over");
        } else {
            nextActionLabel.setText("Click one of the pieces with a black ring");
        }
        rollDiceButton.setEnabled(waitingForRoll);

        DiceRollResult lastRoll = game.getLastRoll();
        if (lastRoll != null) {
            showRoll(lastRoll);
        }

        StringBuilder playersText = new StringBuilder();
        for (Player player : game.getPlayers()) {
            playersText.append(player.getNickname()).append(", ").append(player.getColor().getDisplayName())
                    .append(", ").append(player.countFinishedPieces()).append(" of ").append(Player.PIECES_PER_PLAYER)
                    .append(" home");
            if (player.missesNextTurn()) {
                playersText.append(", misses next turn");
            }
            // A player who finished shows the place, counted from 1
            int place = game.getRanking().indexOf(player) + 1;
            if (place > 0) {
                playersText.append(", place ").append(place);
            }
            playersText.append("\n");
        }
        playersArea.setText(playersText.toString());

        boardPanel.showBoard(game.getBoard(), game.getPlayers());
        boardPanel.setHighlightedPieces(game.getLegalPieces());
    }

    // Shows every die of the roll and the steps it gives, as FR DICE 10 asks
    private void showRoll(DiceRollResult roll) {
        if (roll.hasMultiplierDice()) {
            diceLabel.setText("Step die " + roll.getStepDiceValue() + ", "
                    + roll.getMultiplierDiceType().orElseThrow().getDisplayName() + " " + roll.getMultiplierDiceValue());
            stepsLabel.setText("Track piece " + roll.getStepsForPieceOnBoard() + " steps, home path piece "
                    + roll.getStepDiceValue() + " steps");
        } else {
            diceLabel.setText("Step die " + roll.getStepDiceValue());
            stepsLabel.setText("A piece walks " + roll.getStepDiceValue() + " steps");
        }
    }

    public void showClock(String elapsedTime) {
        clockLabel.setText("Game time " + elapsedTime);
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
     * Clears what an earlier game left on the screen, before a new game starts.
     */
    public void clearForNewGame() {
        diceLabel.setText("Dice not rolled yet");
        stepsLabel.setText(" ");
        messageArea.setText("");
        clockLabel.setText("Game time 00:00:00");
    }

    public void addRollDiceListener(ActionListener listener) {
        rollDiceButton.addActionListener(listener);
    }

    public void addExitGameListener(ActionListener listener) {
        exitGameButton.addActionListener(listener);
    }
}