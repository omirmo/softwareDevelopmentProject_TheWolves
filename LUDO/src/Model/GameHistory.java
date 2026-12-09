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
import java.util.List;

/**
 * The history of all finished games, kept in the CSV file history.csv inside the data folder.
 *
 * A finished game adds exactly one row at the end of the file and older rows are never changed,
 * Reading the file skips rows that are broken and counts them, so one bad row
 * does not hide the whole history, 
 * The file is saved in UTF8, so Hebrew nicknames are kept as they are.
 */
public class GameHistory {

    public static final String HISTORY_FILE = "history.csv";

    // A mark at the very start of the file that tells Excel the file is UTF8, so Hebrew is shown right
    private static final String UTF8_MARK = "\uFEFF";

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
        List<String> lines;
        try {
            lines = Files.readAllLines(historyFile.toPath(), StandardCharsets.UTF_8);
        } catch (IOException readError) {
            throw new IllegalStateException("The game history could not be read.", readError);
        }
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).replace(UTF8_MARK, "").trim();
            // The first line is the header of the template and empty lines carry no game
            if (index == 0 || line.isEmpty()) {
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
     * Saves a finished game as a new row and returns it. The new game gets the next free id.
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
        // An empty file needs the header too, for example after someone cleared it in a text editor
        boolean newFile = !historyFile.exists() || historyFile.length() == 0;
        // true means the row is added at the end and the old rows stay as they are
        try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(historyFile, true), StandardCharsets.UTF_8))) {
            if (newFile) {
                writer.write(UTF8_MARK + GameRecord.CSV_HEADER + "\r\n");
            }
            writer.write(record.toCsvRow() + "\r\n");
        } catch (IOException saveError) {
            throw new IllegalStateException("The game could not be saved in the history. "
                    + "Maybe the file is open in another program.", saveError);
        }
        return record;
    }

    // The ids go up by one, so the next game gets the highest id so far plus one
    private int findNextGameId() {
        int highestId = 0;
        for (GameRecord game : loadGames()) {
            highestId = Math.max(highestId, game.getGameId());
        }
        return highestId + 1;
    }
}
