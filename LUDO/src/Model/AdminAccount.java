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
 */
public class AdminAccount {

    public static final String DEFAULT_PASSWORD = "wolf2026";

    private static final int SALT_BYTES = 16;

    // The table has one row with the salt and the hash
    private static final String CREATE_ADMIN_TABLE = "CREATE TABLE IF NOT EXISTS admin ("
            + "id INTEGER PRIMARY KEY, "
            + "salt TEXT NOT NULL, "
            + "password_hash TEXT NOT NULL)";

    private final QuestionDatabase database;
    private String salt;
    private String passwordHash;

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
