package Model;

import java.util.ArrayList;
import java.util.Comparator;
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

    private final Random random;
    private final DiceRoller diceRoller;
    private final TurnOrder turnOrder;
    private final MoveRules moveRules;
    // Every game has its own bank, so it remembers which questions this game already showed
    private final QuestionBank questionBank;
    // The question the current player must answer now, and the piece that stands on its square.
    // Both stay null while no question is waiting.
    private Question pendingQuestion;
    private GamePiece questionPiece;
    // The six surprise events, each one is its own strategy class
    private final SurpriseDeck surpriseDeck = new SurpriseDeck();
    // How far the piece chosen for the surprise E2 moves back
    private int opponentStepsBack;
    // True when a 6 promised the current player one more roll. A cancelled third 6 never does.
    private int extraRollsWaiting = 0;
    // True when the surprise E6 gave the current player a bonus roll that was not rolled yet
    private boolean bonusRollWaiting = false;
    // The players in the order they finished. The first one has place 1.
    private final List<Player> ranking = new ArrayList<>();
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
     * Creates a game on a board that was already built. The public constructor uses it after the
     * factory built the board.
     */
    GameSession(List<Player> players, Random random, Board board) {
        this(players, random, board, null);
    }

    /**
     * Creates a game with its own question bank. The tests give an empty bank, so they never
     * open the real question database of the game. Without a bank the game loads the real one.
     */
    GameSession(List<Player> players, Random random, Board board, QuestionBank questionBank) {
        if (random == null) {
            throw new IllegalArgumentException("A game needs a source of random numbers.");
        }
        checkPlayersAreValid(players);
        this.difficultyLevel = board.getLevel();
        // We copy the list so that changing the list of the caller later cannot change our game
        this.players = List.copyOf(players);
        this.board = board;
        this.moveRules = new MoveRules(board, this.players);
        this.random = random;
        this.questionBank = questionBank != null ? questionBank : QuestionBank.loadDefault();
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
        // The messages a player can cause come from the texts files, so they show in the chosen language.
        // A message that only a mistake in our own code can cause, like a missing list, stays in English.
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
                throw new IllegalArgumentException(Texts.get("setup.sameColor", player.getColor().getDisplayName()));
            }
            // Dana and dana count as the same nickname, so we compare them in lower case
            if (!nicknamesInUse.add(player.getNickname().toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException(Texts.get("setup.sameNickname", player.getNickname()));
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
     * The players in the order they finished, place 1 first. When the game is over the last
     * player is in the list too. The list is read only.
     */
    public List<Player> getRanking() {
        return List.copyOf(ranking);
    }

    /**
     * The places of the players right now, used when a game is stopped before its end.
     * The players who finished come first in their order. The others follow by how many pieces they
     * finished and then by how far their pieces got on the route, so the row in the history shows
     * the game up to the point where it was stopped.
     */
    public List<Player> getStandingNow() {
        return standingOf(players, ranking);
    }

    // The places of these players when the given ones already finished, in their finishing order
    static List<Player> standingOf(List<Player> players, List<Player> finished) {
        List<Player> standing = new ArrayList<>(finished);
        List<Player> stillPlaying = new ArrayList<>();
        for (Player player : players) {
            if (!finished.contains(player)) {
                stillPlaying.add(player);
            }
        }
        stillPlaying.sort(Comparator.comparingInt(Player::countFinishedPieces)
                .thenComparingInt(GameSession::stepsOnTheRoute).reversed());
        standing.addAll(stillPlaying);
        return List.copyOf(standing);
    }

    // How far all the pieces of a player got on the route together, a piece in the castle counts 0
    private static int stepsOnTheRoute(Player player) {
        int steps = 0;
        for (GamePiece piece : player.getPieces()) {
            if (piece.isOnBoard()) {
                steps += piece.getRoutePosition();
            }
        }
        return steps;
    }

    public boolean isGameOver() {
        return turnPhase == TurnPhase.GAME_OVER;
    }

    /**
     * The question the current player must answer now, or null when no question is waiting.
     */
    public Question getPendingQuestion() {
        return pendingQuestion;
    }

    /**
     * How many 6s in a row the current player rolled in this turn.
     */
    public int getSixesInARow() {
        return sixesInARow;
    }

    /**
     * How many extra rolls the current player is still owed, one for every 6.
     */
    int getExtraRollsWaiting() {
        return extraRollsWaiting;
    }

    /**
     * The current player rolls the dice of this level. If no piece can use the roll, the
     * turn ends at once. Otherwise the player has to choose a piece. A 6 on the step die gives
     * one more roll after the move, and a third 6 in a row is cancelled.
     */
    public DiceRollResult rollDice() {
        if (turnPhase == TurnPhase.GAME_OVER) {
            throw new IllegalStateException("The game is over.");
        }
        if (turnPhase != TurnPhase.WAITING_FOR_ROLL) {
            throw new IllegalStateException("Please choose one of the highlighted pieces before rolling again.");
        }
        Player rollingPlayer = getCurrentPlayer();
        if (bonusRollWaiting) {
            return rollBonusDice(rollingPlayer);
        }
        // This roll uses one of the extra rolls the player is owed
        if (extraRollsWaiting > 0) {
            extraRollsWaiting--;
        }
        lastRoll = rollDiceForThisLevel();
        announce(GameEventType.DICE_ROLLED, rollingPlayer, describeRoll(rollingPlayer, lastRoll));
        // Only the step die counts for the 6 rule, whatever the multiplier die shows
        if (lastRoll.allowsLeavingCastle()) {
            sixesInARow++;
            extraRollsWaiting++;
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

    // The bonus roll of E6 uses the step die and the UltraBoost die on every level. It does not
    // count in the row of 6s, but a 6 here still gives one more roll, see FR SURP 6.
    private DiceRollResult rollBonusDice(Player rollingPlayer) {
        bonusRollWaiting = false;
        lastRoll = diceRoller.rollStepDiceWithMultiplier(DiceType.ULTRA_BOOST);
        announce(GameEventType.DICE_ROLLED, rollingPlayer, "Bonus roll. " + describeRoll(rollingPlayer, lastRoll));
        // The extra roll of an earlier 6 is still owed, so this 6 adds one more and does not replace it
        if (lastRoll.allowsLeavingCastle()) {
            extraRollsWaiting++;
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
    // The bonus roll of E6 comes first, and an extra roll from an earlier 6 is kept for after it.
    // A player who just finished gets no more rolls at all, see FR END 1.
    private void endMove() {
        legalPieces = List.of();
        if (turnPhase == TurnPhase.GAME_OVER) {
            return;
        }
        turnPhase = TurnPhase.WAITING_FOR_ROLL;
        if (getCurrentPlayer().hasFinishedAllPieces()) {
            passTurn();
            return;
        }
        if (bonusRollWaiting) {
            announce(GameEventType.BONUS_ROLL, getCurrentPlayer(),
                    getCurrentPlayer().getNickname() + " rolls the step die and the UltraBoost die now.");
            return;
        }
        if (extraRollsWaiting > 0) {
            announce(GameEventType.EXTRA_ROLL, getCurrentPlayer(),
                    getCurrentPlayer().getNickname() + " rolled a 6 and rolls again.");
            return;
        }
        passTurn();
    }

    private void passTurn() {
        sixesInARow = 0;
        extraRollsWaiting = 0;
        bonusRollWaiting = false;
        legalPieces = List.of();
        turnPhase = TurnPhase.WAITING_FOR_ROLL;
        turnOrder.moveToNextPlayer();
        // A finished player has no more turns, see FR END 1. A player who got the surprise E5
        // loses exactly this one turn, see FR SURP 5. At least two players are still playing,
        // and the skip is cleared when it is used, so this loop always ends.
        while (true) {
            Player candidate = getCurrentPlayer();
            if (candidate.hasFinishedAllPieces()) {
                turnOrder.moveToNextPlayer();
            } else if (candidate.missesNextTurn()) {
                candidate.setMissesNextTurn(false);
                announce(GameEventType.TURN_SKIPPED, candidate, candidate.getNickname() + " misses this turn because of a surprise.");
                turnOrder.moveToNextPlayer();
            } else {
                break;
            }
        }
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
     * The current player moves the chosen piece with the last roll. Then the question or the surprise
     * of the landing square starts, or the player rolls again after a 6, or the turn passes.
     * A wrong choice throws an exception and changes nothing.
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
        resolveLanding(result);
        return result;
    }

    // Looks at the square where a move ended. A question or surprise square starts its event at
    // once, also when the move came from an earlier event, so chains are solved one at a time in
    // the same turn, see FR QST 5 and FR SURP 7. When nothing waits for the player, the move is over.
    private void resolveLanding(MoveResult result) {
        if (turnPhase == TurnPhase.GAME_OVER) {
            return;
        }
        Square landingSquare = result.getLandingSquare();
        if (landingSquare != null && landingSquare.getType() == SquareType.QUESTION) {
            if (askQuestion(result.getPiece(), landingSquare)) {
                return;
            }
        }
        if (landingSquare != null && landingSquare.getType() == SquareType.SURPRISE) {
            drawSurprise(result.getPiece());
            return;
        }
        endMove();
    }

    // Draws one event and lets it work. The game does not know which event it got, it only
    // calls apply, which is the point of the Strategy pattern.
    private void drawSurprise(GamePiece piece) {
        Player player = getCurrentPlayer();
        SurpriseEffect effect = surpriseDeck.draw(random);
        announce(GameEventType.SURPRISE_DRAWN, player, player.getNickname() + " landed on a surprise square. The surprise is "
                + effect.getName() + ".");
        MoveResult result = effect.apply(this, piece);
        if (turnPhase == TurnPhase.WAITING_FOR_OPPONENT_PIECE) {
            return;
        }
        if (result != null) {
            resolveLanding(result);
            return;
        }
        endMove();
    }

    /**
     * Used by the surprise E1. The piece finishes at once, through any block.
     */
    void finishPieceAtOnce(GamePiece piece) {
        piece.moveIntoFinalHome();
        announce(GameEventType.PIECE_FINISHED, getCurrentPlayer(), piece + " goes straight to the finish.");
        checkIfPlayerFinished(getCurrentPlayer());
    }

    // When the fourth piece of a player arrives, the player gets the next place. When only one
    // player is left, that player gets the last place and the game ends, see FR END 2.
    private void checkIfPlayerFinished(Player player) {
        if (!player.hasFinishedAllPieces() || ranking.contains(player)) {
            return;
        }
        ranking.add(player);
        // A player can get the surprise E5 and still finish in the same turn with an extra roll.
        // A finished player has no more turns, so there is no turn left to miss.
        player.setMissesNextTurn(false);
        announce(GameEventType.PLAYER_FINISHED, player, player.getNickname() + " brought all four pieces home and takes place "
                + ranking.size() + ".");
        if (ranking.size() == players.size() - 1) {
            for (Player lastPlayer : players) {
                if (!ranking.contains(lastPlayer)) {
                    ranking.add(lastPlayer);
                }
            }
            turnPhase = TurnPhase.GAME_OVER;
            legalPieces = List.of();
            pendingQuestion = null;
            questionPiece = null;
            announce(GameEventType.GAME_OVER, player, "The game is over. " + describeRanking());
        }
    }

    private String describeRanking() {
        StringBuilder text = new StringBuilder();
        for (int place = 1; place <= ranking.size(); place++) {
            text.append("Place ").append(place).append(" ").append(ranking.get(place - 1).getNickname()).append(". ");
        }
        return text.toString().trim();
    }

    /**
     * Used by the surprise E3. The piece goes back to its castle.
     */
    void sendPieceToCastle(GamePiece piece) {
        piece.sendBackToCastle();
        announce(GameEventType.PIECE_MOVED, getCurrentPlayer(), piece + " goes back to its castle.");
    }

    /**
     * Used by the surprise E4. Moves the piece back with the normal rules and returns what
     * happened, or null when the piece cannot move back at all.
     */
    MoveResult movePieceBack(GamePiece piece, int steps) {
        PieceMove move = new BackwardMove(board, players, piece, steps);
        if (!move.canMoveAtAll()) {
            announce(GameEventType.BLOCK_STOPPED_PIECE, getCurrentPlayer(), piece + " cannot move back from here, so it stays.");
            return null;
        }
        MoveResult result = move.perform();
        announceMove(getCurrentPlayer(), result, false);
        return result;
    }

    /**
     * Used by the surprise E5.
     */
    void skipNextTurnOfCurrentPlayer() {
        getCurrentPlayer().setMissesNextTurn(true);
        // The popup of the surprise already said Miss the next turn, so a second popup is not needed
        announce(GameEventType.TURN_WILL_BE_SKIPPED, getCurrentPlayer(), getCurrentPlayer().getNickname() + " will miss the next turn.");
    }

    /**
     * Used by the surprise E6.
     */
    void giveBonusUltraBoostRoll() {
        bonusRollWaiting = true;
    }

    /**
     * Used by the surprise E2. Rolls one step die for the event.
     */
    int rollOneStepDie() {
        return diceRoller.rollStepDiceOnly().getStepDiceValue();
    }

    /**
     * Used by the surprise E2. Every piece of another player that can move back is offered, so
     * when one opponent has no piece that can move, the player simply picks another opponent.
     * A piece on its home path is never offered, because it never goes back out to the shared track.
     * If no piece of any opponent can move back, the event is cancelled, see FR SURP 3.
     */
    void askToChooseOpponentPiece(int roll, int steps) {
        Player player = getCurrentPlayer();
        List<GamePiece> choices = new ArrayList<>();
        for (Player otherPlayer : players) {
            if (otherPlayer == player) {
                continue;
            }
            for (GamePiece otherPiece : otherPlayer.getPieces()) {
                if (new BackwardMove(board, players, otherPiece, steps).canMoveAtAll()) {
                    choices.add(otherPiece);
                }
            }
        }
        if (choices.isEmpty()) {
            announce(GameEventType.SURPRISE_DRAWN, player, "The die showed " + roll
                    + ", but no piece of another player can move back, so the surprise is cancelled.");
            return;
        }
        opponentStepsBack = steps;
        legalPieces = List.copyOf(choices);
        turnPhase = TurnPhase.WAITING_FOR_OPPONENT_PIECE;
        announce(GameEventType.CHOOSE_OPPONENT_PIECE, player, "The die showed " + roll + ". " + player.getNickname()
                + " chooses a piece of another player to move back " + steps + " squares.");
    }

    /**
     * The current player chooses the piece of another player for the surprise E2. It moves
     * back with the normal capture and block rules, then the move of the current player ends.
     */
    public MoveResult chooseOpponentPiece(GamePiece piece) {
        if (turnPhase != TurnPhase.WAITING_FOR_OPPONENT_PIECE) {
            throw new IllegalStateException("There is no surprise waiting for a piece now.");
        }
        if (piece == null || !legalPieces.contains(piece)) {
            throw new IllegalArgumentException("Please choose one of the highlighted pieces of another player.");
        }
        int startPosition = piece.getRoutePosition();
        PieceMove move = new BackwardMove(board, players, piece, opponentStepsBack);
        MoveResult result = move.perform();
        // The piece belongs to another player, so the message names both players, who chose and whose piece moved.
        // A piece near its start square moves back fewer squares, so the message says how far it really went.
        int squaresBack = startPosition - piece.getRoutePosition();
        Player chooser = getCurrentPlayer();
        announce(GameEventType.PIECE_MOVED, chooser, chooser.getNickname() + " moved " + piece + " of "
                + findOwner(piece).getNickname() + " back " + squaresBack + (squaresBack == 1 ? " square." : " squares."));
        announceBlockAndCapture(chooser, result);
        endMove();
        return result;
    }

    // Returns true when a question is now waiting for an answer
    private boolean askQuestion(GamePiece piece, Square questionSquare) {
        Player player = getCurrentPlayer();
        Question question = questionBank.drawQuestion(questionSquare.getQuestionDifficulty(), random);
        if (question == null) {
            announce(GameEventType.NO_QUESTION, player, "There is no " + questionSquare.getQuestionDifficulty().getDisplayName()
                    + " question in the bank, so " + piece + " stays where it is.");
            return false;
        }
        pendingQuestion = question;
        questionPiece = piece;
        legalPieces = List.of();
        turnPhase = TurnPhase.WAITING_FOR_ANSWER;
        announce(GameEventType.QUESTION_ASKED, player, player.getNickname() + " landed on a "
                + question.getDifficulty().getDisplayName() + " question square and must answer.");
        return true;
    }

    /**
     * The current player answers the waiting question with one of the four answers, counted
     * from 0. A correct answer moves the piece forward and a wrong answer moves it back, by
     * the steps of the question level, with the normal capture and block rules, see FR QST 3
     * and FR QST 6. Returns true when the answer was correct.
     */
    public boolean answerQuestion(int optionIndex) {
        if (turnPhase != TurnPhase.WAITING_FOR_ANSWER) {
            throw new IllegalStateException("There is no question to answer now.");
        }
        if (optionIndex < 0 || optionIndex >= Question.OPTION_COUNT) {
            throw new IllegalArgumentException("Please choose one of the four answers.");
        }
        Player player = getCurrentPlayer();
        Question question = pendingQuestion;
        GamePiece piece = questionPiece;
        pendingQuestion = null;
        questionPiece = null;
        boolean correct = question.isCorrect(optionIndex);
        int steps = question.getDifficulty().getStepsForAnswer();
        PieceMove move;
        if (correct) {
            announce(GameEventType.QUESTION_ANSWERED, player, "Correct answer. " + piece + " moves " + steps + " forward.");
            move = new ForwardMove(board, players, piece, steps);
        } else {
            announce(GameEventType.QUESTION_ANSWERED, player, "Wrong answer. The correct answer is "
                    + question.getCorrectOption() + ". " + piece + " moves back, at most " + steps + " squares.");
            move = new BackwardMove(board, players, piece, steps);
        }
        if (!move.canMoveAtAll()) {
            announce(GameEventType.BLOCK_STOPPED_PIECE, player, piece + " cannot move from here, so it stays.");
            endMove();
            return correct;
        }
        MoveResult result = move.perform();
        announceMove(player, result, false);
        resolveLanding(result);
        return correct;
    }

    // Sends one event for the move and one more for every thing that happened on the way
    private void announceMove(Player player, MoveResult result, boolean wasInCastle) {
        GamePiece piece = result.getPiece();
        if (wasInCastle) {
            announce(GameEventType.PIECE_MOVED, player, player.getNickname() + " brought " + piece + " out of the castle.");
        } else if (result.reachedFinish()) {
            announce(GameEventType.PIECE_FINISHED, player, piece + " of " + player.getNickname() + " reached the finish.");
            checkIfPlayerFinished(player);
        } else {
            announce(GameEventType.PIECE_MOVED, player, player.getNickname() + " moved " + piece + ".");
        }
        announceBlockAndCapture(player, result);
    }

    // Tells about a block that stopped the piece and about a piece it captured
    private void announceBlockAndCapture(Player player, MoveResult result) {
        GamePiece piece = result.getPiece();
        if (result.stoppedBeforeBlock()) {
            announce(GameEventType.BLOCK_STOPPED_PIECE, player, "A block stopped " + piece + " before it walked all its steps.");
        }
        if (result.capturedAPiece()) {
            announce(GameEventType.PIECE_CAPTURED, player, piece + " captured " + result.getCapturedPiece()
                    + ", which goes back to its castle.");
        }
    }

    // The player whose color the piece has
    private Player findOwner(GamePiece piece) {
        for (Player player : players) {
            if (player.getColor() == piece.getOwnerColor()) {
                return player;
            }
        }
        throw new IllegalArgumentException("The piece does not belong to a player of this game.");
    }
}
