package Model;

/**
 * Measures how long a game has been running.
 *
 * The clock remembers the moment the game started. Whoever asks for the time passes the
 * current moment in milliseconds, which is what System.currentTimeMillis returns. That way
 * the tests can pass any moment they like and do not have to wait for real seconds.
 */
public class GameClock {

    private static final int SECONDS_PER_MINUTE = 60;
    private static final int SECONDS_PER_HOUR = 3600;

    private final long startTimeMillis;

    public GameClock(long startTimeMillis) {
        this.startTimeMillis = startTimeMillis;
    }

    /**
     * Whole seconds that passed since the game started. A moment before the start counts
     * as zero, so the screen never shows a negative time.
     */
    public long getElapsedSeconds(long nowMillis) {
        long elapsedMillis = nowMillis - startTimeMillis;
        if (elapsedMillis < 0) {
            return 0;
        }
        return elapsedMillis / 1000; //Convert milliseconds to seconds
    }

    /**
     * Turns a number of seconds into the HH MM SS form with colons that the SRS uses for
     * the game time, for example 3725 seconds becomes 01 02 05 with colons between them.
     */
    public static String formatAsClock(long totalSeconds) {
        long hours = totalSeconds / SECONDS_PER_HOUR;
        long minutes = totalSeconds % SECONDS_PER_HOUR / SECONDS_PER_MINUTE;
        long seconds = totalSeconds % SECONDS_PER_MINUTE;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}