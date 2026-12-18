package Model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One finished game as it is saved in the game history.
 *
 * The history is the CSV file of the course template, so one game is one row with these columns, 
 * using this format: 
 * 		The game id, the level in lower case, the time the game ended, the nicknames of places 1 to 4 and the length of the game. 
 *      A game of 2 or 3 players leaves the last places empty.
 */
public final class GameRecord {

    public static final String CSV_HEADER = "gameID,difficulty,timestamp(DD/MM/YYYY; HH:MM:SS),1st_place_name,"
            + "2nd_place_name,3rd_place_name,4rd_place_name,game_duration(HH:MM:SS)";

    // The template writes the day, the month and the year with slashes, then the time of day.
    // STRICT refuses a day that does not exist, like the 31st of February, instead of quietly
    // moving it to the last day of the month. The strict form needs uuuu for the year.
    public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu;HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);

    // Hours of two digits or more, then minutes and seconds from 00 to 59
    private static final String DURATION_FORM = "\\d{2,}:[0-5]\\d:[0-5]\\d";

    private static final int COLUMN_COUNT = 8;
    private static final int MAX_PLACES = 4;

    private final int gameId;
    private final DifficultyLevel level;
    private final LocalDateTime endTime;
    // The nicknames from place 1 down, between 2 and 4 of them
    private final List<String> rankedNicknames;
    // The length of the game in the HH MM SS form of the template
    private final String duration;

    public GameRecord(int gameId, DifficultyLevel level, LocalDateTime endTime, List<String> rankedNicknames,
                      String duration) {
        if (gameId < 1) {
            throw new IllegalArgumentException("A game id starts from 1.");
        }
        if (level == null || endTime == null) {
            throw new IllegalArgumentException("A saved game needs its level and the time it ended.");
        }
        if (rankedNicknames == null || rankedNicknames.size() < GameSession.MIN_PLAYERS
                || rankedNicknames.size() > MAX_PLACES) {
            throw new IllegalArgumentException("A saved game has between 2 and 4 players.");
        }
        // A game longer than 99 hours still gets saved, so the hours may have more digits
        if (duration == null || !duration.matches(DURATION_FORM)) {
            throw new IllegalArgumentException("The game length must look like 01:05:04, "
                    + "with minutes and seconds below 60.");
        }
        this.gameId = gameId;
        this.level = level;
        this.endTime = endTime;
        this.rankedNicknames = List.copyOf(rankedNicknames);
        this.duration = duration;
    }

    public int getGameId() {
        return gameId;
    }

    public DifficultyLevel getLevel() {
        return level;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public List<String> getRankedNicknames() {
        return rankedNicknames;
    }

    public String getDuration() {
        return duration;
    }

    /**
     * The place of this nickname in the game, 1 for the winner, or 0 when the nickname did not play.
     * Nicknames are compared without caring about small and capital letters, like in the setup.
     */
    public int getPlaceOf(String nickname) {
        for (int place = 0; place < rankedNicknames.size(); place++) {
            if (rankedNicknames.get(place).equalsIgnoreCase(nickname)) {
                return place + 1;
            }
        }
        return 0;
    }

    /**
     * The game as one row of the history file.
     */
    public String toCsvRow() {
        StringBuilder row = new StringBuilder();
        row.append(gameId).append(',');
        row.append(level.name().toLowerCase(Locale.ROOT)).append(',');
        row.append(endTime.format(TIME_FORMAT));
        for (int place = 0; place < MAX_PLACES; place++) {
            row.append(',');
            if (place < rankedNicknames.size()) {
                row.append(rankedNicknames.get(place));
            }
        }
        row.append(',').append(duration);
        return row.toString();
    }

    // Java puts this sign where a byte of the file was not UTF8
    private static final char UNREADABLE_SIGN = '\uFFFD';

    // True when the list has this nickname, small and capital letters do not count
    private static boolean containsIgnoringCase(List<String> nicknames, String nickname) {
        for (String other : nicknames) {
            if (other.equalsIgnoreCase(nickname)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Reads one row of the history file. A row that does not follow the template throws an
     * IllegalArgumentException, so the history can skip it and still show the other games.
     */
    public static GameRecord fromCsvRow(String row) {
        if (row == null) {
            throw new IllegalArgumentException("The row is empty.");
        }
        // The minus one keeps the empty places at the end of the row
        String[] columns = row.split(",", -1);
        if (columns.length != COLUMN_COUNT) {
            throw new IllegalArgumentException("A row needs " + COLUMN_COUNT + " columns.");
        }
        try {
            int gameId = Integer.parseInt(columns[0].trim());
            DifficultyLevel level = DifficultyLevel.valueOf(columns[1].trim().toUpperCase(Locale.ROOT));
            LocalDateTime endTime = LocalDateTime.parse(columns[2].trim(), TIME_FORMAT);
            List<String> nicknames = new ArrayList<>();
            for (int place = 0; place < MAX_PLACES; place++) {
                String nickname = columns[3 + place].trim();
                if (nickname.isEmpty()) {
                    continue;
                }
                // The places are filled from the first one, so a name after an empty place would move up.
                // A name twice, or a sign of a byte that could not be read, is not a real game either.
                if (nicknames.size() != place) {
                    throw new IllegalArgumentException("A row has an empty place before a filled place.");
                }
                if (nickname.indexOf(UNREADABLE_SIGN) >= 0 || containsIgnoringCase(nicknames, nickname)) {
                    throw new IllegalArgumentException("A row has a nickname that cannot be right.");
                }
                nicknames.add(nickname);
            }
            return new GameRecord(gameId, level, endTime, nicknames, columns[7].trim());
        } catch (DateTimeParseException wrongTime) {
            throw new IllegalArgumentException("The time of the game is not in the template form.", wrongTime);
        }
    }
}
