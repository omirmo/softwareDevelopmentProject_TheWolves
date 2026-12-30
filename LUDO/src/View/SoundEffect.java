package View;

/**
 * The short sounds of the game. Each one is a small WAV file in the sounds folder.
 */
public enum SoundEffect {
    // The dice roll on the table
    DICE("dice.wav"),
    // A piece touches a square on its way, so every jump is heard
    STEP("step.wav"),
    // A piece is put down on its new square
    MOVE("move.wav"),
    // A piece hits a piece of another player and sends it home
    CAPTURE("capture.wav"),
    // A Double Block stops a piece
    BLOCK("block.wav"),
    // A piece reaches the finish in the middle
    FINISH("finish.wav"),
    // A question window opens
    QUESTION("question.wav"),
    // The player chose the correct answer
    CORRECT("correct.wav"),
    // The player chose a wrong answer
    WRONG("wrong.wav"),
    // A piece landed on a surprise square
    SURPRISE("surprise.wav"),
    // A player brought all four pieces home
    PLAYER_DONE("player-done.wav"),
    // The game is over
    GAME_OVER("game-over.wav");

    private final String fileName;

    SoundEffect(String fileName) {
        this.fileName = fileName;
    }

    /**
     * The name of the WAV file of this sound inside the sounds folder.
     */
    public String getFileName() {
        return fileName;
    }
}
