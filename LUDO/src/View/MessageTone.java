package View;

import Model.GameEventType;

import java.awt.Color;

/**
 * The kinds of messages in the list next to the board, every kind with its own color.
 *
 * Every color has a kind for the light look and a kind for the dark look. The messages always stand on
 * the card and never on the background picture, so we compare the colors only with the card. All of them
 * have a contrast of at least 4.5 to 1 with it, which the accessibility guide WCAG asks for small text.
 * The words of a message say everything too, so a player who does not see the colors misses nothing.
 */
enum MessageTone {
    // Things that happen all the time, like a roll or a move
    QUIET(Shade.MUTED.get(false), Shade.MUTED.get(true)),
    // Whose turn it is now, and one more roll
    TURN(Shade.ACCENT_TEXT.get(false), Shade.ACCENT_TEXT.get(true)),
    // A piece is home, a player finished, the game is over
    GOOD(new Color(20, 110, 56), new Color(126, 214, 150)),
    // A capture, a block, a turn that is lost, or something the player cannot do now
    BAD(Shade.DANGER.get(false), Shade.DANGER.get(true)),
    // Everything about a question
    QUESTION(new Color(146, 84, 4), new Color(250, 200, 96)),
    // Everything about a surprise
    SURPRISE(new Color(122, 40, 160), new Color(212, 156, 242));

    private final Color light;
    private final Color dark;

    MessageTone(Color light, Color dark) {
        this.light = light;
        this.dark = dark;
    }

    /**
     * The color of the words in the light look or in the dark look.
     */
    Color getColor(boolean darkLook) {
        return darkLook ? dark : light;
    }

    /**
     * The kind of message that belongs to an event of the game.
     */
    static MessageTone of(GameEventType type) {
        switch (type) {
            case TURN_PASSED:
            case EXTRA_ROLL:
            case BONUS_ROLL:
                return TURN;
            case PIECE_FINISHED:
            case PLAYER_FINISHED:
            case GAME_OVER:
                return GOOD;
            case PIECE_CAPTURED:
            case BLOCK_STOPPED_PIECE:
            case THIRD_SIX_CANCELLED:
            case TURN_WILL_BE_SKIPPED:
            case TURN_SKIPPED:
                return BAD;
            case QUESTION_ASKED:
            case QUESTION_ANSWERED:
            case NO_QUESTION:
                return QUESTION;
            case SURPRISE_DRAWN:
            case CHOOSE_OPPONENT_PIECE:
                return SURPRISE;
            default:
                return QUIET;
        }
    }
}
