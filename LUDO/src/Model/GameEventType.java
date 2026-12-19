package Model;

/**
 * The kinds of things that can happen in a game and that the screen may want to show.
 */
public enum GameEventType {

    // The current player rolled the dice
    DICE_ROLLED,

    // No piece could use the roll, so the turn passes at once
    NO_LEGAL_MOVE,

    // A piece moved, out of the castle or along its route
    PIECE_MOVED,

    // A Double Block of another player stopped a piece before it walked all its steps
    BLOCK_STOPPED_PIECE,

    // A piece landed on a single piece of another player and sent it back to its castle
    PIECE_CAPTURED,

    // A piece reached the finish in the middle
    PIECE_FINISHED,

    // A piece stopped on a question square and a question is shown
    QUESTION_ASKED,

    // The player answered and the piece moves forward or back
    QUESTION_ANSWERED,

    // The bank has no question of the needed level, so the piece stays
    NO_QUESTION,

    // A piece stopped on a surprise square and one event was drawn
    SURPRISE_DRAWN,

    // The surprise E2 waits for the player to choose a piece of another player
    CHOOSE_OPPONENT_PIECE,

    // The surprise E6 gives the player a bonus roll right now
    BONUS_ROLL,

    // The surprise E5 marks the player, who will miss the next turn. The popup of the surprise
    // already named it, so this event only goes into the list of messages.
    TURN_WILL_BE_SKIPPED,
    // A player misses this turn because of the surprise E5
    TURN_SKIPPED,

    // The step die showed 6, so the same player rolls again
    EXTRA_ROLL,

    // A third 6 in a row was cancelled and the turn passed
    THIRD_SIX_CANCELLED,

    // The turn passed to the next player
    TURN_PASSED,

    // All four pieces of a player reached the finish and the player got a place
    PLAYER_FINISHED,

    // Only one player is left, so the game ended
    GAME_OVER
}