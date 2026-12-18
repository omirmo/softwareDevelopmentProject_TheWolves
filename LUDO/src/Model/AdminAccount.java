package Model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HexFormat;

import org.mindrot.jbcrypt.BCrypt;

/**
 * The administrator password that protects the question management screens.
 *
 * The password itself is never saved. The database keeps only a bcrypt hash of it, see SEC 3 in our SRS.
 * To check a password we hash the typed password the same way and compare the two hashes.
 *
 * The password is kept in the table admin of the question database, in one row.
 * A new database gets the default password written below.
 * 
 * A salted hash keeps the password safe without saving the password itself
 * Before hashing we add a random text called a salt, so two equal passwords get different hashes
 * At login we hash the typed password with the same salt and compare it with the saved hash
 *
 * bcrypt is slow on purpose. One hash takes about a quarter of a second, so guessing millions of
 * passwords would take years, while one login still feels instant. The salt is kept inside the
 * bcrypt hash itself. Older versions of the game saved one fast SHA 256 hash instead. Such a hash
 * still works once, and the first right login saves the password again as a bcrypt hash.
 *
 * bcrypt comes from the open source project jBCrypt by Damien Miller, thank you to its author.
 * github.com/djmdjm/jBCrypt, ISC License.
 *
 * After three wrong passwords in a row the login is locked for 60 seconds, so guessing the
 * password takes a very long time, see FR ADMIN 9. The wrong tries and the end of the lock are saved
 * in the database too, so closing the game and opening it again does not end the lock.
 *
 * Everybody can read the default password in our report, so it protects nothing. The first
 * login with it must choose a new password of at least 8 characters, see FR ADMIN 10.
 */
public class AdminAccount {

    public static final String DEFAULT_PASSWORD = "wolf2026";

    public static final int MAX_WRONG_TRIES = 3;
    public static final long LOCK_MILLIS = 60_000;
    public static final int MIN_PASSWORD_LENGTH = 8;

    // How slow bcrypt is. Every step up doubles the time of one hash, 12 takes about a quarter of a second.
    private static final int BCRYPT_ROUNDS = 12;
    // The salt column says bcrypt for a bcrypt hash, an older SHA 256 hash has its own salt there
    private static final String BCRYPT_MARK = "bcrypt";

    // The table has one row with the salt, the hash, the wrong tries in a row and the end of the lock
    private static final String CREATE_ADMIN_TABLE = "CREATE TABLE IF NOT EXISTS admin ("
            + "id INTEGER PRIMARY KEY, "
            + "salt TEXT NOT NULL, "
            + "password_hash TEXT NOT NULL, "
            + "wrong_tries INTEGER NOT NULL DEFAULT 0, "
            + "locked_until INTEGER NOT NULL DEFAULT 0)";

    private final QuestionDatabase database;
    private String salt;
    private String passwordHash;
    // Wrong passwords typed in a row since the last right one or the last lock
    private int wrongTriesInARow = 0;
    // The time when the lock ends, in milliseconds. Zero means the login is not locked.
    private long lockedUntilMillis = 0;

    /**
     * Reads the administrator password of this database, and saves the default password
     * the first time.
     */
    public AdminAccount(QuestionDatabase database) {
        if (database == null) {
            throw new IllegalArgumentException("The administrator account needs the question database.");
        }
        this.database = database;
        loadOrCreatePassword();
    }

    /**
     * Checks a password typed in the login window. The time is passed in, so a test can choose it.
     * A wrong password counts as a wrong try, and the third wrong try in a row locks the login.
     */
    public LoginResult tryLogin(String password, long nowMillis) {
        if (isLocked(nowMillis)) {
            return LoginResult.LOCKED;
        }
        if (!checkPassword(password)) {
            wrongTriesInARow++;
            if (wrongTriesInARow >= MAX_WRONG_TRIES) {
                lockedUntilMillis = nowMillis + LOCK_MILLIS;
                wrongTriesInARow = 0;
            }
            saveLockState();
            return LoginResult.WRONG_PASSWORD;
        }
        wrongTriesInARow = 0;
        saveRightLogin(password);
        if (DEFAULT_PASSWORD.equals(password)) {
            return LoginResult.MUST_CHANGE_PASSWORD;
        }
        return LoginResult.SUCCESS;
    }

    // A right password starts the count of wrong tries again and saves it, so a restart never
    // remembers old wrong tries. A right password with an old SHA 256 hash is saved again as a bcrypt hash
    private void saveRightLogin(String password) {
        saveLockState();
        if (!BCRYPT_MARK.equals(salt)) {
            savePassword(password);
        }
    }

    /**
     * Replaces the password with a new one. A new password needs at least 8 characters, no spaces,
     * and it cannot be the default password. A password that breaks a rule is not saved and the
     * message says which rule it broke.
     * Every kind of space counts, a tab and the wide spaces of a word processor too, and so do the
     * invisible signs like a zero width space, because the user cannot see them and would not be able
     * to type the password again.
     * The default password in capital letters is still the default password.
     */
    public void changePassword(String newPassword) {
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("The new password needs at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (hasAnySpace(newPassword)) {
            throw new IllegalArgumentException("The new password cannot have spaces.");
        }
        if (DEFAULT_PASSWORD.equalsIgnoreCase(newPassword)) {
            throw new IllegalArgumentException("The new password cannot be the default password.");
        }
        savePassword(newPassword);
    }

    // True when the text has a space of any kind, a tab, a new line or an invisible sign.
    // A zero width space and the UTF8 mark are invisible signs of the kind Java calls FORMAT.
    private static boolean hasAnySpace(String text) {
        for (int i = 0; i < text.length(); i++) {
            char letter = text.charAt(i);
            if (Character.isWhitespace(letter) || Character.isSpaceChar(letter)
                    || Character.getType(letter) == Character.FORMAT) {
                return true;
            }
        }
        return false;
    }

    /**
     * True while the login is locked after three wrong passwords.
     */
    public boolean isLocked(long nowMillis) {
        // When the clock of the computer was moved back, the saved end of the lock is far away.
        // A lock never lasts more than 60 seconds from now, so we bring the end back.
        if (lockedUntilMillis - nowMillis > LOCK_MILLIS) {
            lockedUntilMillis = nowMillis + LOCK_MILLIS;
            saveLockState();
        }
        return nowMillis < lockedUntilMillis;
    }

    /**
     * How many whole seconds are left until the lock ends, rounded up, or 0 when there is no lock.
     */
    public long getSecondsLeftInLock(long nowMillis) {
        if (!isLocked(nowMillis)) {
            return 0;
        }
        return (lockedUntilMillis - nowMillis + 999) / 1000;
    }

    /**
     * True when the password is the administrator password.
     */
    public boolean checkPassword(String password) {
        if (password == null || passwordHash == null) {
            return false;
        }
        if (BCRYPT_MARK.equals(salt)) {
            try {
                // checkpw hashes the typed password with the salt inside the saved hash and compares them
                return BCrypt.checkpw(password, passwordHash);
            } catch (IllegalArgumentException brokenHash) {
                // A saved hash that is not a bcrypt hash never matches
                return false;
            }
        }
        // An old SHA 256 hash. MessageDigest.isEqual always compares every byte, so the time it takes
        // tells nothing about how much of the hash was right.
        byte[] typed = oldHash(salt == null ? "" : salt, password).getBytes(StandardCharsets.UTF_8);
        byte[] saved = passwordHash.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(typed, saved);
    }

    // Reads the row of the admin table, or writes the default password when the table is still empty
    private void loadOrCreatePassword() {
        try (Connection connection = database.connect(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_ADMIN_TABLE);
            addLockColumnsIfMissing(statement);
            try (ResultSet row = statement.executeQuery(
                    "SELECT salt, password_hash, wrong_tries, locked_until FROM admin WHERE id = 1")) {
                if (row.next()) {
                    salt = row.getString("salt");
                    passwordHash = row.getString("password_hash");
                    wrongTriesInARow = row.getInt("wrong_tries");
                    lockedUntilMillis = row.getLong("locked_until");
                    return;
                }
            }
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The administrator password could not be read.", databaseError);
        }
        savePassword(DEFAULT_PASSWORD);
    }

    // The admin table of an older version of the game has no columns for the lock, so we add them
    private static void addLockColumnsIfMissing(Statement statement) throws SQLException {
        boolean hasLockColumns = false;
        try (ResultSet columns = statement.executeQuery("PRAGMA table_info(admin)")) {
            while (columns.next()) {
                if ("locked_until".equals(columns.getString("name"))) {
                    hasLockColumns = true;
                }
            }
        }
        if (!hasLockColumns) {
            statement.execute("ALTER TABLE admin ADD COLUMN wrong_tries INTEGER NOT NULL DEFAULT 0");
            statement.execute("ALTER TABLE admin ADD COLUMN locked_until INTEGER NOT NULL DEFAULT 0");
        }
    }

    // Saves the wrong tries and the end of the lock, so they stay after the game is closed
    private void saveLockState() {
        String save = "UPDATE admin SET wrong_tries = ?, locked_until = ? WHERE id = 1";
        try (Connection connection = database.connect(); PreparedStatement statement = connection.prepareStatement(save)) {
            statement.setInt(1, wrongTriesInARow);
            statement.setLong(2, lockedUntilMillis);
            statement.executeUpdate();
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The administrator login could not be saved.", databaseError);
        }
    }

    // Hashes the password with bcrypt and a new random salt, and saves the hash in the database
    private void savePassword(String password) {
        String newHash = BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_ROUNDS, new SecureRandom()));
        // A new password starts with no wrong tries and no lock
        String save = "INSERT OR REPLACE INTO admin (id, salt, password_hash, wrong_tries, locked_until) VALUES (1, ?, ?, 0, 0)";
        try (Connection connection = database.connect(); PreparedStatement statement = connection.prepareStatement(save)) {
            statement.setString(1, BCRYPT_MARK);
            statement.setString(2, newHash);
            statement.executeUpdate();
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The administrator password could not be saved.", databaseError);
        }
        salt = BCRYPT_MARK;
        passwordHash = newHash;
    }

    // The SHA 256 hash of the salt and the password together, written as hex text.
    // Only older versions of the game saved it, so it is used only to check such a password once.
    static String oldHash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(result);
        } catch (NoSuchAlgorithmException missingAlgorithm) {
            throw new IllegalStateException("Java has no SHA 256 on this computer.", missingAlgorithm);
        }
    }
}
