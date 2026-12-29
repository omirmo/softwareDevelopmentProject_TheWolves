package View;

import Model.Question;
import Model.Texts;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * The one window of the application.
 *
 * The window holds every screen and switches between them with a CardLayout, which shows
 * one panel at a time like a deck of cards. Controllers call the show methods below to
 * move between screens, so the screens never need to know about each other.
 *
 * The screens are S1 the main menu, S2 the game setup, S3 the game, S5 the results,
 * S6 the game history, S8 the question management and the How to play screen. The question
 * window S4, the login window S7 and the question form S9 are small windows that open on top of this one.
 */
public class MainWindow extends JFrame {

    // CardLayout finds each screen by a name, so we keep the names in one place
    private static final String MAIN_MENU_SCREEN = "mainMenu";
    private static final String GAME_SETUP_SCREEN = "gameSetup";
    private static final String GAME_SCREEN = "game";
    private static final String GAME_HISTORY_SCREEN = "gameHistory";
    private static final String QUESTION_MANAGEMENT_SCREEN = "questionManagement";
    private static final String RESULTS_SCREEN = "results";
    private static final String HOW_TO_PLAY_SCREEN = "howToPlay";

    private final CardLayout screenLayout = new CardLayout();
    private final JPanel screenContainer = newScreenHolder(screenLayout);
    private final MainMenuPanel mainMenuPanel = new MainMenuPanel();
    private final GameSetupPanel gameSetupPanel = new GameSetupPanel();
    private final GamePanel gamePanel = new GamePanel();
    private final ResultsPanel resultsPanel = new ResultsPanel();
    private final GameHistoryPanel gameHistoryPanel = new GameHistoryPanel();
    private final QuestionManagementPanel questionManagementPanel = new QuestionManagementPanel();
    private final HowToPlayPanel howToPlayPanel = new HowToPlayPanel();
    // The screen that is shown now, and the screen the rules were opened from
    private String currentScreen = MAIN_MENU_SCREEN;
    private String screenBeforeRules = MAIN_MENU_SCREEN;
    // What the X of the window does, the game controller replaces it
    private Runnable closeRequest = this::closeWindow;

    public MainWindow(String windowTitle) {
        super(windowTitle);
        // The logo of Team Wolf is the icon of the window and of the taskbar
        setIconImages(WolfBrand.windowIcons());
        // The X of the window asks first while a game runs, like the Exit game button, see FR MENU 4.
        // So the window does not close by itself, the controller decides.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                closeRequest.run();
            }
        });

        screenContainer.add(mainMenuPanel, MAIN_MENU_SCREEN);
        screenContainer.add(gameSetupPanel, GAME_SETUP_SCREEN);
        screenContainer.add(gamePanel, GAME_SCREEN);
        screenContainer.add(resultsPanel, RESULTS_SCREEN);
        screenContainer.add(gameHistoryPanel, GAME_HISTORY_SCREEN);
        screenContainer.add(questionManagementPanel, QUESTION_MANAGEMENT_SCREEN);
        screenContainer.add(howToPlayPanel, HOW_TO_PLAY_SCREEN);
        setContentPane(screenContainer);
        // In Hebrew and Arabic the screens start on the right, and the popups follow the window
        TextDirection.applyTo(this);

        // The window starts at nine tenths of the screen, so the taskbar stays in sight. A 1280 by 720
        // screen gets about 1150 by 650, which the SRS asks to fit, and a 4K screen gets about 3450 by 1950,
        // so the game is not a small box in the middle. It never starts smaller than the screens need.
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(UiScale.startSize(screen.width, screen.height));
        setMinimumSize(new Dimension(900, 600));
        // Passing null puts the window in the middle of the screen
        setLocationRelativeTo(null);
        // When the window grows or goes to full screen, the text and the buttons grow with it
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                scaleScreens();
            }
        });
        showMainMenuScreen();
    }

    // Scales every screen to the size of the window right now, see UiScale
    private void scaleScreens() {
        float factor = UiScale.factorFor(getWidth(), getHeight());
        UiScale.setCurrentFactor(factor);
        UiScale.apply(screenContainer, factor);
        screenContainer.revalidate();
        screenContainer.repaint();
    }

    /**
     * Makes the holder of all the screens. It also paints the background the player chose, see Backdrop.
     * It is a method of its own so a test can check that the holder really paints the backgrounds.
     */
    static BackdropPanel newScreenHolder(CardLayout layout) {
        return new BackdropPanel(layout);
    }

    // Shows one screen. Some screens build new rows when they open, so they are scaled again here.
    private void showScreen(String screenName) {
        // Rows that a screen built just now get the direction of the language too
        TextDirection.applyTo(screenContainer);
        screenLayout.show(screenContainer, screenName);
        currentScreen = screenName;
        scaleScreens();
    }

    public MainMenuPanel getMainMenuPanel() {
        return mainMenuPanel;
    }

    public GameSetupPanel getGameSetupPanel() {
        return gameSetupPanel;
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }

    public ResultsPanel getResultsPanel() {
        return resultsPanel;
    }

    public GameHistoryPanel getGameHistoryPanel() {
        return gameHistoryPanel;
    }

    public QuestionManagementPanel getQuestionManagementPanel() {
        return questionManagementPanel;
    }

    public HowToPlayPanel getHowToPlayPanel() {
        return howToPlayPanel;
    }

    /**
     * Sets what happens when the user clicks the X of the window. The game controller asks first while
     * a game runs. Until it is set the X closes the game.
     */
    public void setCloseRequest(Runnable closeRequest) {
        this.closeRequest = closeRequest;
    }

    public void showMainMenuScreen() {
        showScreen(MAIN_MENU_SCREEN);
    }

    public void showGameSetupScreen() {
        showScreen(GAME_SETUP_SCREEN);
    }

    public void showGameScreen() {
        showScreen(GAME_SCREEN);
    }

    public void showResultsScreen() {
        showScreen(RESULTS_SCREEN);
    }

    public void showGameHistoryScreen() {
        showScreen(GAME_HISTORY_SCREEN);
    }

    public void showQuestionManagementScreen() {
        showScreen(QUESTION_MANAGEMENT_SCREEN);
    }

    /**
     * Shows the rules of the game. They open from the main menu and also in the middle of a game.
     */
    public void showHowToPlayScreen() {
        if (!isShowingRules()) {
            screenBeforeRules = currentScreen;
        }
        howToPlayPanel.showFromTheTop();
        showScreen(HOW_TO_PLAY_SCREEN);
    }

    /**
     * Goes back to the screen the rules were opened from, the main menu or the running game.
     */
    public void closeHowToPlayScreen() {
        showScreen(screenBeforeRules);
    }

    boolean isShowingRules() {
        return currentScreen.equals(HOW_TO_PLAY_SCREEN);
    }

    boolean isShowingGame() {
        return currentScreen.equals(GAME_SCREEN);
    }

    /**
     * Shows a small popup that explains why the user cannot continue, for example
     * when two players picked the same color.
     */
    public void showErrorMessage(String message) {
        new MessageDialog(this, Texts.get("popup.cannotContinue"), message, LineIcon.Sign.WARNING).ask();
    }

    /**
     * Shows a small popup with good news or a short explanation.
     */
    public void showInformationMessage(String message) {
        new MessageDialog(this, Texts.get("popup.info"), message, LineIcon.Sign.INFORMATION).ask();
    }

    /**
     * Asks a yes or no question and returns true when the user chose Yes.
     */
    public boolean askForConfirmation(String title, String question) {
        return new MessageDialog(this, title, question, LineIcon.Sign.QUESTION).ask();
    }

    /**
     * Opens the question window S4 and waits until the player chose an answer.
     * Returns the chosen answer, counted from 0.
     */
    public int askQuestion(String playerNickname, Question question) {
        return new QuestionDialog(this, playerNickname, question).askForAnswer();
    }

    /**
     * Opens the administrator login window. Returns the typed password, or null when it was cancelled.
     */
    public String askAdminPassword() {
        return new AdminLoginDialog(this).askForPassword();
    }

    /**
     * Creates the window to add a question, when the question is null, or to edit the given question.
     * The controller opens it and reads the typed fields from it.
     */
    public QuestionFormDialog createQuestionForm(Question question) {
        return new QuestionFormDialog(this, question);
    }

    /**
     * Opens the window for a new administrator password. Returns it, or null when it was cancelled.
     */
    public String askNewAdminPassword() {
        return new NewPasswordDialog(this).askForNewPassword();
    }

    /**
     * Closes the window. Since it is the only window, the application ends with it.
     */
    public void closeWindow() {
        // The music plays on a thread of its own that would keep the program open, so it stops first
        MusicPlayer.shared().close();
        dispose();
    }
}
