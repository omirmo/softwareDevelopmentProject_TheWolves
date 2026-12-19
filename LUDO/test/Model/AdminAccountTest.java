package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of AdminAccount, the password that protects the question management.
 *
 * Every test gets a new empty folder from JUnit with a new question database in it,
 * so every test starts with the default password and no wrong tries.
 * The time is passed to the account by the test, so no test has to wait 60 real seconds.
 * Every test method checks one thing only.
 */
class AdminAccountTest {

    @TempDir
    File testFolder;

    private QuestionDatabase database;
    private AdminAccount account;
    // A made up start time in milliseconds, the tests count from here
    private static final long START = 1_000_000;

    @BeforeEach
    void createAccount() {
        database = new QuestionDatabase(new File(testFolder, "questions.db"));
        account = new AdminAccount(database);
    }

    // Types the same wrong password the given number of times at the start time
    private void typeWrongPassword(int times) {
        for (int i = 0; i < times; i++) {
            account.tryLogin("wrongpass", START);
        }
    }

    // Reads the saved hash straight from the admin table of the database
    private String storedHash() throws SQLException {
        try (Connection connection = database.connect(); Statement statement = connection.createStatement();
             ResultSet row = statement.executeQuery("SELECT password_hash FROM admin")) {
            row.next();
            return row.getString("password_hash");
        }
    }

    // AA01. A new database has the default password, and logging in with it asks for a new password
    @Test
    void defaultPasswordAsksForANewPassword() {
        assertEquals(LoginResult.MUST_CHANGE_PASSWORD, account.tryLogin(AdminAccount.DEFAULT_PASSWORD, START));
    }

    // AA02. A wrong password is refused
    @Test
    void wrongPasswordIsRefused() {
        assertEquals(LoginResult.WRONG_PASSWORD, account.tryLogin("wolf2025", START));
    }

    // AA03. No password at all, null, is refused too
    @Test
    void missingPasswordIsRefused() {
        assertEquals(LoginResult.WRONG_PASSWORD, account.tryLogin(null, START));
    }

    // AA04. Two wrong passwords in a row do not lock the login yet
    @Test
    void twoWrongPasswordsDoNotLock() {
        typeWrongPassword(2);

        assertEquals(false, account.isLocked(START));
    }

    // AA05. The third wrong password in a row locks the login
    @Test
    void thirdWrongPasswordLocksTheLogin() {
        typeWrongPassword(3);

        assertEquals(true, account.isLocked(START));
    }

    // AA06. While the login is locked even the right password is not checked
    @Test
    void rightPasswordIsNotCheckedWhileLocked() {
        typeWrongPassword(3);

        assertEquals(LoginResult.LOCKED, account.tryLogin(AdminAccount.DEFAULT_PASSWORD, START + 59_000));
    }

    // AA07. Exactly 60 seconds later the lock is over and the right password works again
    @Test
    void lockEndsAfterSixtySeconds() {
        typeWrongPassword(3);

        assertEquals(LoginResult.MUST_CHANGE_PASSWORD,
                account.tryLogin(AdminAccount.DEFAULT_PASSWORD, START + AdminAccount.LOCK_MILLIS));
    }

    // AA08. A right password starts the count again, so two wrong, one right and two wrong do not lock
    @Test
    void rightPasswordResetsTheWrongTries() {
        typeWrongPassword(2);
        account.tryLogin(AdminAccount.DEFAULT_PASSWORD, START);
        typeWrongPassword(2);

        assertEquals(false, account.isLocked(START));
    }

    // AA09. Right after the lock the window says 60 seconds
    @Test
    void sixtySecondsLeftRightAfterTheLock() {
        typeWrongPassword(3);

        assertEquals(60, account.getSecondsLeftInLock(START));
    }

    // AA10. Half a second before the end of the lock the window still says 1 second
    @Test
    void secondsLeftAreRoundedUp() {
        typeWrongPassword(3);

        assertEquals(1, account.getSecondsLeftInLock(START + 59_500));
    }

    // AA11. When the lock is over no seconds are left
    @Test
    void noSecondsLeftWhenTheLockIsOver() {
        typeWrongPassword(3);

        assertEquals(0, account.getSecondsLeftInLock(START + 60_000));
    }

    // AA12. A new password of 7 characters is one character too short
    @Test
    void newPasswordOfSevenCharactersIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> account.changePassword("abcd123"));
    }

    // AA13. A new password with a space in it is refused
    @Test
    void newPasswordWithASpaceIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> account.changePassword("abcd 1234"));
    }

    // AA14. The default password cannot be chosen again as the new password
    @Test
    void defaultPasswordCannotBeTheNewPassword() {
        assertThrows(IllegalArgumentException.class, () -> account.changePassword(AdminAccount.DEFAULT_PASSWORD));
    }

    // AA15. After the change the new password logs in
    @Test
    void newPasswordLogsIn() {
        account.changePassword("abcd1234");

        assertEquals(LoginResult.SUCCESS, account.tryLogin("abcd1234", START));
    }

    // AA16. After the change the default password does not log in any more
    @Test
    void defaultPasswordStopsWorkingAfterTheChange() {
        account.changePassword("abcd1234");

        assertEquals(LoginResult.WRONG_PASSWORD, account.tryLogin(AdminAccount.DEFAULT_PASSWORD, START));
    }

    // AA17. The new password is saved in the database, so it still works after the game starts again
    @Test
    void newPasswordIsKeptInTheDatabase() {
        account.changePassword("abcd1234");

        AdminAccount afterRestart = new AdminAccount(database);

        assertEquals(LoginResult.SUCCESS, afterRestart.tryLogin("abcd1234", START));
    }

    // AA18. The database keeps a bcrypt hash, which is always 60 characters long
    @Test
    void databaseKeepsABcryptHashOf60Characters() throws SQLException {
        account.changePassword("abcd1234");

        assertEquals(60, storedHash().length());
    }

    // AA19. The password itself is nowhere in the saved hash
    @Test
    void savedHashDoesNotContainThePassword() throws SQLException {
        account.changePassword("abcd1234");

        assertEquals(-1, storedHash().indexOf("abcd1234"));
    }

    // Saves a hash the way older versions of the game did, one SHA 256 round with a salt
    private void saveOldHash(String password) throws SQLException {
        try (Connection connection = database.connect(); Statement statement = connection.createStatement()) {
            statement.execute("UPDATE admin SET salt = '00ff', password_hash = '"
                    + AdminAccount.oldHash("00ff", password) + "' WHERE id = 1");
        }
    }

    // AA20. The lock stays when the game is closed and opened again
    @Test
    void lockStaysAfterRestart() {
        typeWrongPassword(3);

        AdminAccount afterRestart = new AdminAccount(database);

        assertEquals(true, afterRestart.isLocked(START));
    }

    // AA21. Two wrong passwords before a restart and one after it still lock the login
    @Test
    void wrongTriesAreCountedAcrossARestart() {
        typeWrongPassword(2);
        AdminAccount afterRestart = new AdminAccount(database);
        afterRestart.tryLogin("wrongpass", START);

        assertEquals(true, afterRestart.isLocked(START));
    }

    // AA22. When the clock of the computer is moved back an hour, the lock still lasts only 60 seconds
    @Test
    void clockMovedBackDoesNotMakeTheLockLonger() {
        typeWrongPassword(3);

        assertEquals(60, account.getSecondsLeftInLock(START - 3_600_000));
    }

    // AA23. A new password with a tab in it is refused
    @Test
    void newPasswordWithATabIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> account.changePassword("abcd\t1234"));
    }

    // AA24. A new password with the wide space of a word processor is refused
    @Test
    void newPasswordWithAWideSpaceIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> account.changePassword("abcd\u00A01234"));
    }

    // AA25. The default password in capital letters is still the default password
    @Test
    void defaultPasswordInCapitalsIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> account.changePassword("WOLF2026"));
    }

    // AA26. A password saved by an older version of the game still logs in
    @Test
    void oldHashStillLogsIn() throws SQLException {
        saveOldHash("oldpass99");
        AdminAccount afterUpdate = new AdminAccount(database);

        assertEquals(LoginResult.SUCCESS, afterUpdate.tryLogin("oldpass99", START));
    }

    // AA27. A wrong password is refused by an old hash too
    @Test
    void oldHashRefusesAWrongPassword() throws SQLException {
        saveOldHash("oldpass99");
        AdminAccount afterUpdate = new AdminAccount(database);

        assertEquals(LoginResult.WRONG_PASSWORD, afterUpdate.tryLogin("oldpass98", START));
    }

    // AA28. After the first right login an old hash is saved again as a bcrypt hash
    @Test
    void oldHashIsReplacedByBcrypt() throws SQLException {
        saveOldHash("oldpass99");
        new AdminAccount(database).tryLogin("oldpass99", START);

        assertEquals("$2a$", storedHash().substring(0, 4));
    }

    // AA29. A right password starts the count of wrong tries again, also after the game was closed
    @Test
    void rightPasswordClearsTheWrongTriesForTheNextStart() {
        typeWrongPassword(2);
        account.tryLogin(AdminAccount.DEFAULT_PASSWORD, START);
        AdminAccount afterRestart = new AdminAccount(database);
        afterRestart.tryLogin("wrongpass", START);

        assertEquals(false, afterRestart.isLocked(START));
    }

    // AA30. A new password with an invisible zero width space is refused
    @Test
    void newPasswordWithAnInvisibleSignIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> account.changePassword("wolfpack\u200B2027"));
    }
}
