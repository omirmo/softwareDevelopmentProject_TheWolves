package Model;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * The history of all finished games, kept in the CSV file history.csv inside the data folder.
 *
 * A finished game adds exactly one row at the end of the file and older rows are never changed,
 * see FR END 4. Reading the file skips rows that are broken and counts them, so one bad row
 * does not hide the whole history, see FR HIST 6.
 * The file is saved in UTF8, so Hebrew nicknames are kept as they are.
 */
public class GameHistory {

    public static final String HISTORY_FILE = "history.csv";

    // A mark at the very start of the file that tells Excel the file is UTF8, so Hebrew is shown right
    private static final String UTF8_MARK = "\uFEFF";
    // The same mark as the three bytes that are really written in the file
    private static final byte[] UTF8_MARK_BYTES = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private final File historyFile;
    // How many rows the last reading had to skip
    private int skippedRowCount = 0;

    public GameHistory(File historyFile) {
        if (historyFile == null) {
            throw new IllegalArgumentException("The game history needs a file.");
        }
        this.historyFile = historyFile;
    }

    /**
     * The history file of the game, inside the data folder.
     */
    public static GameHistory openDefault() {
        return new GameHistory(DataFolder.getFile(HISTORY_FILE));
    }

    public File getHistoryFile() {
        return historyFile;
    }

    /**
     * Reads every valid game of the file, oldest first. A missing file means no games yet.
     */
    public List<GameRecord> loadGames() {
        skippedRowCount = 0;
        List<GameRecord> games = new ArrayList<>();
        if (!historyFile.exists()) {
            return games;
        }
        for (String fileLine : readLines()) {
            String line = cleanLine(fileLine);
            // The header of the template and empty lines carry no game.
            // The header is found by its text, so a file whose header was deleted still shows its first game.
            if (line.isEmpty() || isHeader(line)) {
                continue;
            }
            try {
                games.add(GameRecord.fromCsvRow(line));
            } catch (IllegalArgumentException brokenRow) {
                skippedRowCount++;
            }
        }
        return games;
    }

    /**
     * How many broken rows the last call of loadGames skipped.
     */
    public int getSkippedRowCount() {
        return skippedRowCount;
    }

    /**
     * Saves a game as a new row and returns it, a game played to the end or a game that was stopped.
     * The new game gets the next free id.
     * A missing file is created first with the header row of the template, see AVL 3.
     */
    public GameRecord saveFinishedGame(DifficultyLevel level, List<Player> ranking, String duration,
                                       LocalDateTime endTime) {
        if (ranking == null) {
            throw new IllegalArgumentException("Saving a game needs its ranking.");
        }
        List<String> nicknames = new ArrayList<>();
        for (Player player : ranking) {
            nicknames.add(player.getNickname());
        }
        GameRecord record = new GameRecord(findNextGameId(), level, endTime, nicknames, duration);
        byte[] oldBytes = readOldBytes();
        // A file with no text needs the header too, for example after someone cleared it in a text editor.
        // Some editors leave only the UTF8 mark in a cleared file, so that file has no text either.
        boolean newFile = hasNoText(oldBytes);
        // A text editor may save the last line without a line break at its end.
        // Then the new row must start on a new line, or it would be glued to the last game and both are lost.
        boolean needsLineBreak = !newFile && oldBytes[oldBytes.length - 1] != '\n';
        // true means the row is added at the end and the old rows stay as they are
        try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(historyFile, true), StandardCharsets.UTF_8))) {
            if (newFile) {
                // The mark is written only when the file does not have it already
                String mark = oldBytes.length == 0 ? UTF8_MARK : "";
                writer.write(mark + GameRecord.CSV_HEADER + "\r\n");
            } else if (needsLineBreak) {
                writer.write("\r\n");
            }
            writer.write(record.toCsvRow() + "\r\n");
        } catch (IOException saveError) {
            throw new IllegalStateException("The game could not be saved in the history. "
                    + "Maybe the file is open in another program.", saveError);
        }
        return record;
    }

    // The bytes the file has now, or no bytes when there is no file yet
    private byte[] readOldBytes() {
        if (!historyFile.exists()) {
            return new byte[0];
        }
        try {
            return Files.readAllBytes(historyFile.toPath());
        } catch (IOException readError) {
            throw new IllegalStateException("The game could not be saved in the history. "
                    + "Maybe the file is open in another program.", readError);
        }
    }

    // A file has no text when it is empty or when it holds only the UTF8 mark
    private static boolean hasNoText(byte[] bytes) {
        return bytes.length == 0 || Arrays.equals(bytes, UTF8_MARK_BYTES);
    }

    /**
     * Sums up the games of one nickname, how many it played, how many it won and its average place.
     * Nicknames are compared without caring about small and capital letters.
     */
    public static PlayerSummary summarize(List<GameRecord> games, String nickname) {
        int gamesPlayed = 0;
        int wins = 0;
        int placeSum = 0;
        for (GameRecord game : games) {
            int place = game.getPlaceOf(nickname);
            if (place > 0) {
                gamesPlayed++;
                placeSum += place;
                if (place == 1) {
                    wins++;
                }
            }
        }
        return new PlayerSummary(nickname, gamesPlayed, wins, placeSum);
    }

    /**
     * Every nickname that appears in these games, once, in the order of the alphabet.
     * Nicknames that differ only in small and capital letters count as one, see FR HIST 5.
     */
    public static List<String> findNicknames(List<GameRecord> games) {
        // The key is the nickname in small letters, the value is the first way it was written
        Map<String, String> nicknames = new TreeMap<>();
        for (GameRecord game : games) {
            for (String nickname : game.getRankedNicknames()) {
                nicknames.putIfAbsent(nickname.toLowerCase(Locale.ROOT), nickname);
            }
        }
        return new ArrayList<>(nicknames.values());
    }

    // The ids go up by one, so the next game gets the highest id so far plus one.
    // A broken row still counts when its first column is a number, so its id is never given again.
    private int findNextGameId() {
        int highestId = 0;
        if (!historyFile.exists()) {
            return 1;
        }
        for (String fileLine : readLines()) {
            String line = cleanLine(fileLine);
            if (line.isEmpty() || isHeader(line)) {
                continue;
            }
            String firstColumn = line.split(",", -1)[0].trim();
            try {
                highestId = Math.max(highestId, Integer.parseInt(firstColumn));
            } catch (NumberFormatException notAnId) {
                // This row has no id at all, so it cannot hold an id that is already used
            }
        }
        // A changed file could hold the largest whole number as an id, and one more does not exist
        if (highestId == Integer.MAX_VALUE) {
            throw new IllegalStateException("The game history has no free game id left.");
        }
        return highestId + 1;
    }

    // All the lines of the file as they are written in it. Bytes that are not UTF8, for example from an
    // editor that saved the file in another code, become the replacement sign, so one bad row never hides
    // the whole history. A row with that sign is then skipped as a broken row.
    private List<String> readLines() {
        try {
            String text = new String(Files.readAllBytes(historyFile.toPath()), StandardCharsets.UTF_8);
            if (text.isEmpty()) {
                return List.of();
            }
            return Arrays.asList(text.split("\\R"));
        } catch (IOException readError) {
            throw new IllegalStateException("The game history could not be read.", readError);
        }
    }

    // A line without the UTF8 mark and without spaces at its ends
    private static String cleanLine(String line) {
        return line.replace(UTF8_MARK, "").trim();
    }

    // The header line of the template is the only line that starts with the word gameID
    private static boolean isHeader(String line) {
        return line.toLowerCase(Locale.ROOT).startsWith("gameid");
    }
}
