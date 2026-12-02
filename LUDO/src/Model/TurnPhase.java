package Model;

/**
 * The two steps of a turn.
 *
 * identifies if the turn is waiting for a roll or for a user choice
 */
public enum TurnPhase {

    // The current player has to roll the dice
    WAITING_FOR_ROLL,

    // The current player rolled and has to click one of the pieces that can move
    WAITING_FOR_PIECE_CHOICE,

    // A piece stopped on a question square and the current player has to answer
    WAITING_FOR_ANSWER,

    // The surprise E2 asks the current player to click a piece of another player
    WAITING_FOR_OPPONENT_PIECE,

    // All players but one finished, nobody can act any more
    GAME_OVER
}