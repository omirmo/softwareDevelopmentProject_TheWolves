package Model;

import java.io.File;

/**
 * The folder where the game keeps the files it writes, the question database and the game history.
 *
 * The name of the folder is in FOLDER_NAME below, and it sits in the folder the game was started from.
 * When the JAR is opened with a double click, that is the folder of the JAR, and when the game
 * runs in Eclipse, that is the project folder. The folder is created when it is missing,
 * so a new computer needs nothing prepared, see AVL 3 in our SRS.
 */
public final class DataFolder {

    public static final String FOLDER_NAME = "ludo-data";

    // Only static methods, so nobody needs an object of this class
    private DataFolder() {
    }

    /**
     * Returns the data folder and creates it first when it does not exist yet.
     */
    public static File getFolder() {
        File folder = new File(FOLDER_NAME).getAbsoluteFile();
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IllegalStateException("The game cannot create its data folder " + folder.getPath()
                    + ". Please start the game from a folder you can write to.");
        }
        return folder;
    }

    /**
     * Returns a file with the given name inside the data folder. The file itself may still be missing.
     */
    public static File getFile(String fileName) {
        return new File(getFolder(), fileName);
    }
}