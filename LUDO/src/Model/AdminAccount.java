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

/**
 * The administrator password that protects the question management screens.
 *
 * The password itself is never saved. The database keeps a random salt and the SHA 256 hash
 * of the salt together with the password, see SEC 3 in our SRS. To check a password we hash it
 * again with the same salt and compare the two hashes.
 *
 * The password is kept in the table admin of the question database, in one row.
 * A new database gets the default password written below.
 * 
 * A salted hash keeps the password safe without saving the password itself
 * Before hashing we add a random text called a salt, so two equal passwords get different hashes
 * At login we hash the typed password with the same salt and compare it with the saved hash
 *
 * After three wrong passwords in a row the login is locked for 60 seconds, so guessing the
 * password takes a very long time, see FR ADMIN 9. The lock is kept only while the game runs.
 *
 * Everybody can read the default password in our report, so it protects nothing. The first
 * login with it must choose a new password of at least 8 characters, see FR ADMIN 10.
 */
public class AdminAccount {

    public static final String DEFAULT_PASSWORD = "wolf2026";

    public static final int MAX_WRONG_TRIES = 3;
    public static final long LOCK_MILLIS = 60_000;
    public static final int MIN_PASSWORD_LENGTH = 8;

    private static final int SALT_BYTES = 16;

    // The table has one row with the salt and the hash
    private static final String CREATE_ADMIN_TABLE = "CREATE TABLE IF NOT EXISTS admin ("
            + "id INTEGER PRIMARY KEY, "
            + "salt TEXT NOT NULL, "
            + "password_hash TEXT NOT NULL)";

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
            return LoginResult.WRONG_PASSWORD;
        }
        wrongTriesInARow = 0;
        if (DEFAULT_PASSWORD.equals(password)) {
            return LoginResult.MUST_CHANGE_PASSWORD;
        }
        return LoginResult.SUCCESS;
    }

    /**
     * Replaces the password with a new one. A new password needs at least 8 characters, no spaces,
     * and it cannot be the default password. A password that breaks a rule is not saved and the
     * message says which rule it broke.
     */
    public void changePassword(String newPassword) {
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("The new password needs at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (newPassword.contains(" ")) {
            throw new IllegalArgumentException("The new password cannot have spaces.");
        }
        if (DEFAULT_PASSWORD.equals(newPassword)) {
            throw new IllegalArgumentException("The new password cannot be the default password.");
        }
        savePassword(newPassword);
    }

    /**
     * True while the login is locked after three wrong passwords.
     */
    public boolean isLocked(long nowMillis) {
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
        if (password == null) {
            return false;
        }
        return hash(salt, password).equals(passwordHash);
    }

    // Reads the row of the admin table, or writes the default password when the table is still empty
    private void loadOrCreatePassword() {
        try (Connection connection = database.connect(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_ADMIN_TABLE);
            try (ResultSet row = statement.executeQuery("SELECT salt, password_hash FROM admin WHERE id = 1")) {
                if (row.next()) {
                    salt = row.getString("salt");
                    passwordHash = row.getString("password_hash");
                    return;
                }
            }
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The administrator password could not be read.", databaseError);
        }
        savePassword(DEFAULT_PASSWORD);
    }

    // Makes a new salt, hashes the password with it and saves both in the database
    private void savePassword(String password) {
        String newSalt = newSalt();
        String newHash = hash(newSalt, password);
        String save = "INSERT OR REPLACE INTO admin (id, salt, password_hash) VALUES (1, ?, ?)";
        try (Connection connection = database.connect(); PreparedStatement statement = connection.prepareStatement(save)) {
            statement.setString(1, newSalt);
            statement.setString(2, newHash);
            statement.executeUpdate();
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The administrator password could not be saved.", databaseError);
        }
        salt = newSalt;
        passwordHash = newHash;
    }

    // A salt is a random value, so two equal passwords never give the same hash
    private static String newSalt() {
        byte[] bytes = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    // The SHA 256 hash of the salt and the password together, written as hex text
    private static String hash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(result);
        } catch (NoSuchAlgorithmException missingAlgorithm) {
            throw new IllegalStateException("Java has no SHA 256 on this computer.", missingAlgorithm);
        }
    }
}
