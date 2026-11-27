package Model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * One Ludo game, from the moment the players are set up.
 *
 * When it is created it checks the setup rules, so an invalid game can never exist. Then
 * it prepares the starting state. All pieces are in their castles, the board is built,
 * a random player is chosen to start and the game clock starts running.
 *
 * During the game it runs the turns. The current player rolls the dice, the game finds
 * the pieces that can use the roll. If no piece can move, the turn passes at once, unless
 * the step die showed 6, which gives one more roll. Only the current player can act, because every action
 * here works on the current player only.
 *
 * The game is also the subject of the Observer pattern. Everything that happens is sent as
 * a GameEvent to every GameEventListener, so the screen can show it without the game
 * knowing anything about the screen.
 */
public class GameSession {

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;

    // The third 6 in a row on the step die is cancelled, see FR DICE 6
    public static final int SIXES_IN_A_ROW_CANCELLED = 3;

    private final DifficultyLevel difficultyLevel;
    private final List<Player> players;
    private final Board board;
    private final Player firstPlayer;
    private final GameClock gameClock;

    private final DiceRoller diceRoller;
    private final TurnOrder turnOrder;
    private final MoveRules moveRules;
    private TurnPhase turnPhase = TurnPhase.WAITING_FOR_ROLL;
    // Stays null until the first roll of the game
    private DiceRollResult lastRoll;
    // The pieces the current player may click after the roll. Empty while waiting for a roll.
    private List<GamePiece> legalPieces = List.of();
    // Everybody who wants to hear about the events of this game
    private final List<GameEventListener> listeners = new ArrayList<>();
    // How many 6s the current player rolled in a row during this turn
    private int sixesInARow = 0;

    /**
     * Creates a new game. The random Type is used to build the board, to choose the first player and to roll the dice
     */
    public GameSession(DifficultyLevel difficultyLevel, List<Player> players, Random random) {
        this(players, random, createBoard(difficultyLevel, random));
    }

    /**
     * Creates a game on a board that was already built. The tests use it with a board they
     * built from their own random source, so their fake dice only need the dice values.
     */
    GameSession(List<Player> players, Random random, Board board) {
        if (random == null) {
            throw new IllegalArgumentException("A game needs a source of random numbers.");
        }
        checkPlayersAreValid(players);
        this.difficultyLevel = board.getLevel();
        // We copy the list so that changing the list of the caller later cannot change our game
        this.players = List.copyOf(players);
        this.board = board;
        this.moveRules = new MoveRules(board, this.players);
        // The SRS says the first player is chosen at random and then the order stays fixed
        this.firstPlayer = this.players.get(random.nextInt(this.players.size())); // this will later be sent into Model/TurnOrder to set it as the randomly chosen first to play
        this.gameClock = new GameClock(System.currentTimeMillis());

        this.diceRoller = new DiceRoller(random);
        this.turnOrder = new TurnOrder(this.players, firstPlayer);
    }

    // The factory chooses the board class of the level, see BoardFactory
    private static Board createBoard(DifficultyLevel difficultyLevel, Random random) {
        if (difficultyLevel == null) {
            throw new IllegalArgumentException("Please choose a difficulty level.");
        }
        if (random == null) {
            throw new IllegalArgumentException("A game needs a source of random numbers.");
        }
        return BoardFactory.createBoard(difficultyLevel, random);
    }

    /**
     * checks that the list isnt null, that it contains 2 to 4 players, and checks their colors and names
     */
    private static void checkPlayersAreValid(List<Player> players) {
        if (players == null) {
            throw new IllegalArgumentException("A game needs a list of players.");
        }
        if (players.size() < MIN_PLAYERS || players.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "A game needs between " + MIN_PLAYERS + " and " + MAX_PLAYERS + " players, but got " + players.size() + ".");
        }
        // Set.add returns false when the value is already in the set, which is how we spot a repeat
        Set<PlayerColor> colorsInUse = new HashSet<>();
        Set<String> nicknamesInUse = new HashSet<>();
        for (Player player : players) {
            if (player == null) {
                throw new IllegalArgumentException("One of the players is missing.");
            }
            if (!colorsInUse.add(player.getColor())) {
                throw new IllegalArgumentException(
                        "Each player must have a different color, but " + player.getColor().getDisplayName() + " was chosen twice.");
            }
            // Dana and dana count as the same nickname, so we compare them in lower case
            if (!nicknamesInUse.add(player.getNickname().toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException(
                        "Each player must have a different nickname, but " + player.getNickname() + " was used twice.");
            }
        }
    }

    
    public DifficultyLevel getDifficultyLevel() {
        return difficultyLevel;
    }
    public List<Player> getPlayers() {
        return players;
    }
    public int getPlayerCount() {
        return players.size();
    }
    public Board getBoard() {
        return board;
    }
    public Player getFirstPlayer() {
        return firstPlayer;
    }

    /**
     * The game time as text in the HH MM SS form of the SRS.
     */
    public String getElapsedTimeText() {
        return GameClock.formatAsClock(gameClock.getElapsedSeconds(System.currentTimeMillis()));
    }
    public Player getCurrentPlayer() {
        return turnOrder.getCurrentPlayer();
    }
    public Player getNextPlayer() {
        return turnOrder.getNextPlayer();
    }
    public TurnPhase getTurnPhase() {
        return turnPhase;
    }

    /**
     * The most recent roll of the game, or null before the first roll.
     */
    public DiceRollResult getLastRoll() {
        return lastRoll;
    }

    /**
     * The pieces the current player may choose now. The list is read only.
     * If it is empty right after a roll, that roll had no legal move and the turn already passed.
     */
    public List<GamePiece> getLegalPieces() {
        return legalPieces;
    }

    /**
     * Adds a listener that hears about every event of this game from now on.
     */
    public void addGameEventListener(GameEventListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("A listener cannot be missing.");
        }
        listeners.add(listener);
    }

    public void removeGameEventListener(GameEventListener listener) {
        listeners.remove(listener);
    }

    // Tells every listener what happened. We copy the list first, so a listener may remove itself safely.
    private void announce(GameEventType type, Player player, String message) {
        GameEvent event = new GameEvent(type, player, message);
        for (GameEventListener listener : List.copyOf(listeners)) {
            listener.onGameEvent(event);
        }
    }

    /**
     * How many 6s in a row the current player rolled in this turn.
     */
    public int getSixesInARow() {
        return sixesInARow;
    }

    /**
     * The current player rolls the dice of this level. If no piece can use the roll, the
     * turn ends at once. Otherwise the player has to choose a piece. A 6 on the step die gives
     * one more roll after the move, and a third 6 in a row is cancelled.
     */
    public DiceRollResult rollDice() {
        if (turnPhase != TurnPhase.WAITING_FOR_ROLL) {
            throw new IllegalStateException("Please choose one of the highlighted pieces before rolling again.");
        }
        Player rollingPlayer = getCurrentPlayer();
        lastRoll = rollDiceForThisLevel();
        announce(GameEventType.DICE_ROLLED, rollingPlayer, describeRoll(rollingPlayer, lastRoll));
        // Only the step die counts for the 6 rule, whatever the multiplier die shows
        if (lastRoll.allowsLeavingCastle()) {
            sixesInARow++;
        } else {
            sixesInARow = 0;
        }
        if (sixesInARow == SIXES_IN_A_ROW_CANCELLED) {
            announce(GameEventType.THIRD_SIX_CANCELLED, rollingPlayer,
                    "A third 6 in a row is cancelled, so " + rollingPlayer.getNickname() + " does not move.");
            passTurn();
            return lastRoll;
        }
        legalPieces = moveRules.findLegalPieces(rollingPlayer, lastRoll);
        if (legalPieces.isEmpty()) {
            announce(GameEventType.NO_LEGAL_MOVE, rollingPlayer, "No piece of " + rollingPlayer.getNickname() + " can use this roll.");
            endMove();
        } else {
            turnPhase = TurnPhase.WAITING_FOR_PIECE_CHOICE;
        }
        return lastRoll;
    }

    // Shows every die and the steps they give, as FR DICE 10 asks
    private static String describeRoll(Player player, DiceRollResult roll) {
        String text = player.getNickname() + " rolled " + roll.getStepDiceValue();
        if (roll.hasMultiplierDice()) {
            text += " on the step die and " + roll.getMultiplierDiceValue() + " on the "
                    + roll.getMultiplierDiceType().orElseThrow().getDisplayName() + ". A piece on a track walks "
                    + roll.getStepsForPieceOnBoard() + " steps, a piece on its home path walks " + roll.getStepDiceValue() + " steps.";
        } else {
            text += ".";
        }
        return text;
    }

    // After a move, or a roll that could not be used, the same player rolls again after a 6.
    // Capturing or finishing a piece never gives an extra roll, see FR DICE 5.
    private void endMove() {
        legalPieces = List.of();
        turnPhase = TurnPhase.WAITING_FOR_ROLL;
        if (lastRoll.allowsLeavingCastle()) {
            announce(GameEventType.EXTRA_ROLL, getCurrentPlayer(),
                    getCurrentPlayer().getNickname() + " rolled a 6 and rolls again.");
            return;
        }
        passTurn();
    }

    private void passTurn() {
        sixesInARow = 0;
        legalPieces = List.of();
        turnPhase = TurnPhase.WAITING_FOR_ROLL;
        turnOrder.moveToNextPlayer();
        announce(GameEventType.TURN_PASSED, getCurrentPlayer(), "Now it is the turn of " + getCurrentPlayer().getNickname() + ".");
    }

    // Easy rolls only the step die, Medium adds the Boost die and Hard adds the UltraBoost die
    private DiceRollResult rollDiceForThisLevel() {
        if (difficultyLevel.usesMultiplierDice()) {
            return diceRoller.rollStepDiceWithMultiplier(difficultyLevel.getMultiplierDiceType().orElseThrow());
        }
        return diceRoller.rollStepDiceOnly();
    }
    
    /**
     * The current player moves the chosen piece with the last roll, and then the turn
     * passes to the next player. A wrong choice throws an exception and changes nothing.
     * The result tells what happened on the way, for example a capture.
     */
    public MoveResult movePiece(GamePiece piece) {
        if (turnPhase != TurnPhase.WAITING_FOR_PIECE_CHOICE) {
            throw new IllegalStateException("Please roll the dice first.");
        }
        if (piece == null) {
            throw new IllegalArgumentException("Please choose a piece to move.");
        }
        Player currentPlayer = getCurrentPlayer();
        if (piece.getOwnerColor() != currentPlayer.getColor()) {
            throw new IllegalArgumentException("It is the turn of " + currentPlayer.getNickname()
                    + ". Please choose one of the " + currentPlayer.getColor().getDisplayName() + " pieces.");
        }
        if (!legalPieces.contains(piece)) {
            throw new IllegalArgumentException("This piece cannot use this roll of " + moveRules.getStepsFor(piece, lastRoll)
                    + " steps. Please choose one of the highlighted pieces.");
        }
        boolean wasInCastle = piece.isInCastle();
        MoveResult result = moveRules.applyMove(piece, lastRoll);
        announceMove(currentPlayer, result, wasInCastle);
        endMove();
        return result;
    }

    // Sends one event for the move and one more for every thing that happened on the way
    private void announceMove(Player player, MoveResult result, boolean wasInCastle) {
        GamePiece piece = result.getPiece();
        if (wasInCastle) {
            announce(GameEventType.PIECE_MOVED, player, player.getNickname() + " brought " + piece + " out of the castle.");
        } else if (result.reachedFinish()) {
            announce(GameEventType.PIECE_FINISHED, player, piece + " of " + player.getNickname() + " reached the finish.");
        } else {
            announce(GameEventType.PIECE_MOVED, player, player.getNickname() + " moved " + piece + ".");
        }
        if (result.stoppedBeforeBlock()) {
            announce(GameEventType.BLOCK_STOPPED_PIECE, player, "A block stopped " + piece + " before it walked all its steps.");
        }
        if (result.capturedAPiece()) {
            announce(GameEventType.PIECE_CAPTURED, player, piece + " captured " + result.getCapturedPiece()
                    + ", which goes back to its castle.");
        }
    }
}

