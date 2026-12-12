package Model;

/**
 * What happened when someone typed a password in the administrator login.
 */
public enum LoginResult {
    // The password is right and the question management may open
    SUCCESS,
    // The password is right, but it is still the default one, so a new password must be chosen first
    MUST_CHANGE_PASSWORD,
    // The password is wrong
    WRONG_PASSWORD,
    // Three wrong passwords in a row locked the login for a while, so the password was not even checked
    LOCKED
}
