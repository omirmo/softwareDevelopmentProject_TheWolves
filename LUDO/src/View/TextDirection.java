package View;

/**
 * Keeps English sentences that hold a Hebrew nickname in the right order on the screen.
 *
 * A Swing label decides the direction of its text by the first letter it finds.
 * When a sentence starts with a Hebrew nickname, the label thinks the whole sentence
 * is Hebrew and shows it from right to left, so the English words come out reversed.
 *
 * The fix puts an invisible left to right mark at the start of every line. The label
 * then reads the line as English, and the Hebrew nickname inside it still shows
 * correctly from right to left.
 *
 * This is used only for labels and popups. The message list and the players list are
 * text areas, they already show these lines correctly, and the mark breaks them.
 */
final class TextDirection {

    // The invisible mark that tells Swing the line is written from left to right
    private static final String LEFT_TO_RIGHT_MARK = "\u200E";

    // Nobody creates an object of this class, it only holds the method below
    private TextDirection() {
    }

    /**
     * Returns the same text with the invisible mark at the start of every line.
     */
    static String leftToRight(String text) {
        if (text == null) {
            return null;
        }
        // A popup shows each line as its own label, so every line gets its own mark
        return LEFT_TO_RIGHT_MARK + text.replace("\n", "\n" + LEFT_TO_RIGHT_MARK);
    }
}
