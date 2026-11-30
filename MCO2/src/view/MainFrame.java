
package view;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

import controller.*;
import model.*;
import persistence.LeaderboardFileHandler;
import persistence.SettingsFileHandler;

/**
 * Represents the main application window of Candy Courier.
 * Manages the application's screens, navigation, game sessions,
 * settings, saved adventures, leaderboard, and application exit process.
 *
 * @author Katelyn and Shaira
 * @version 3.0
 */
public class MainFrame extends JFrame {

    /** Manages the layout and navigation between application screens. */
    private final CardLayout cards = new CardLayout();

    /** Root panel containing all application screens. */
    private final JPanel root = new JPanel(cards);

    /** Controls the main game logic and session operations. */
    private final GameController controller;

    /** Displays the active gameplay screen. */
    private final GamePanel gameplay;

    /** Displays the player leaderboard. */
    private final LeaderboardPanel leaderboard;

    /** Displays the main menu screen. */
    private final MainMenuPanel menu;

    /** Displays the application settings screen. */
    private final SettingsPanel settingsPanel;

    /** Displays the available saved adventures. */
    private final SaveSelectionPanel saveSelection;

    /** Stores the application's current settings. */
    private final AppSettings settings;

    /** Handles loading and saving application settings. */
    private final SettingsFileHandler settingsFileHandler;

    /** Displays the gameplay instructions. */
    private final HowToPlayPanel howToPlay;

    /** Stores the player name temporarily before starting an adventure. */
    private String pendingPlayerName;

    /**
     * Constructs the main application window.
     * Initializes the controllers, panels, settings, window properties,
     * and navigation components before displaying the main menu.
     */
    public MainFrame() {
        super("Candy Courier");

        howToPlay = new HowToPlayPanel(this);
        root.add(howToPlay, "howToPlay");

        settingsFileHandler =
            new SettingsFileHandler("settings.properties");

        settings = settingsFileHandler.loadSettings();

        LeaderboardController lc = new LeaderboardController(
            new Leaderboard(),
            new LeaderboardFileHandler("leaderboard.txt")
        );

        controller = new GameController(new Game(), lc);

        menu = new MainMenuPanel(this);

        PlayerSetupPanel setup = new PlayerSetupPanel(this);

        settingsPanel = new SettingsPanel(this);

        gameplay = new GamePanel(this, controller);

        leaderboard = new LeaderboardPanel(
            controller.getLeaderboardController(),
            this::showMenu
        );

        saveSelection = new SaveSelectionPanel(this);

        root.add(menu, "menu");
        root.add(setup, "setup");
        root.add(gameplay, "game");
        root.add(leaderboard, "leaderboard");
        root.add(settingsPanel, "settings");
        root.add(saveSelection, "saves");

        root.setBackground(Ui.BACKGROUND);

        setContentPane(root);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                closeApplication();
            }
        });

        setMinimumSize(new Dimension(1050, 700));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        showMenu();
    }

    /**
     * Returns the game controller used by the application.
     *
     * @return the current GameController instance
     */
    public GameController getController() {
        return controller;
    }

    /**
     * Returns the application's current settings.
     *
     * @return the current AppSettings instance
     */
    public AppSettings getSettings() {
        return settings;
    }

    /**
     * Checks whether the Save and Continue feature is enabled.
     *
     * @return true if Save and Continue is enabled, false otherwise
     */
    public boolean isSaveContinueEnabled() {
        return settings.isSaveContinueEnabled();
    }

    // ==========================================
    // NAVIGATION
    // ==========================================

    /**
     * Displays the main menu and refreshes its available buttons.
     */
    public void showMenu() {
        menu.refreshButtons();
        cards.show(root, "menu");
    }

    /**
     * Refreshes the buttons displayed on the main menu.
     */
    public void refreshMenuButtons() {
        menu.refreshButtons();
    }

    /**
     * Displays the player setup screen.
     */
    public void showSetup() {
        cards.show(root, "setup");
    }

    /**
     * Displays the application settings screen.
     */
    public void showSettings() {
        cards.show(root, "settings");
    }

    /**
     * Refreshes and displays the leaderboard screen.
     */
    public void showLeaderboard() {
        leaderboard.refreshLeaderboard();
        cards.show(root, "leaderboard");
    }

    /**
     * Displays the saved adventure selection screen.
     * Prevents access when the Save and Continue feature is disabled.
     */
    public void showSaveSelection() {
        if (!settings.isSaveContinueEnabled()) {
            Ui.message(this,
                "Save and Continue is currently disabled in Settings.");
            return;
        }

        saveSelection.refreshSaves();
        cards.show(root, "saves");
    }

    // ==========================================
    // SETTINGS
    // ==========================================

    /**
     * Updates the application's settings and saves the changes.
     * Refreshes the main menu buttons and gameplay settings afterward.
     *
     * @param useAppendixFiles whether Appendix E file input/output is enabled
     * @param enableSaveContinue whether the Save and Continue feature is enabled
     */
    public void updateSettings(
        boolean useAppendixFiles,
        boolean enableSaveContinue
    ) {
        settings.setAppendixFileIOEnabled(useAppendixFiles);
        settings.setSaveContinueEnabled(enableSaveContinue);

        if (!settingsFileHandler.saveSettings(settings)) {
            Ui.message(this,
                "Settings could not be saved. The current selections "
                + "will remain active until the application closes.");
        }

        menu.refreshButtons();
        gameplay.refreshOptionalFeatureSettings();
    }

    /**
     * Displays the visual notes retrieved from Appendix E.
     * Presents the notes in a scrollable text area that cannot be edited.
     */
    public void showAppendixEVisualNotes() {
        String notes = controller.getAppendixEVisualNotes();

        JTextArea textArea = new JTextArea(notes, 22, 72);
        textArea.setEditable(false);
        textArea.setLineWrap(false);
        textArea.setCaretPosition(0);
        textArea.setFont(
            new Font(Font.MONOSPACED, Font.PLAIN, 12)
        );

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(760, 430));

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            "Appendix E - Visual Notes",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==========================================
    // START NEW ADVENTURE
    // ==========================================

    /**
     * Starts a new adventure for the specified player.
     * Checks whether an existing saved adventure needs to be replaced,
     * initializes the game, and displays the gameplay screen.
     *
     * @param name the name of the player starting the adventure
     */
    public void startGame(String name) {

        boolean overwrite = false;

        if (controller.hasSavedGame(name)) {

            overwrite = Ui.confirm(
                this,
                "EXISTING ADVENTURE",
                "A saved adventure for " + name
                    + " already exists. Starting again will "
                    + "permanently replace it.",
                "REPLACE SAVE",
                "CANCEL"
            );

            if (!overwrite) {
                return;
            }
        }

        boolean started = controller.startNewGame(
            name,
            settings.isAppendixFileIOEnabled(),
            overwrite
        );

        if (!started) {
            Ui.message(this,
                "The new adventure could not be started.");
            return;
        }

        if (settings.isAppendixFileIOEnabled()
                && !controller.getAppendixDataStatus()
                    .contains("successfully")) {

            Ui.message(this, controller.getAppendixDataStatus());
        }

        gameplay.refreshAll();
        gameplay.showWorld();

        cards.show(root, "game");
    }

    // ==========================================
    // CONTINUE SAVED ADVENTURE
    // ==========================================

    /**
     * Loads and continues an existing saved adventure.
     * Checks whether saving is enabled, loads the player's saved data,
     * and displays the gameplay screen if loading is successful.
     *
     * @param playerName the name associated with the saved adventure
     */
    public void continueGame(String playerName) {

        if (!settings.isSaveContinueEnabled()) {
            Ui.message(this,
                "Save and Continue is currently disabled in Settings.");
            return;
        }

        if (!controller.loadSavedGame(playerName)) {
            Ui.message(this,
                "That saved adventure could not be loaded.");

            saveSelection.refreshSaves();
            return;
        }

        gameplay.refreshAll();
        gameplay.showWorld();

        cards.show(root, "game");
    }

    // Opens the save selection screen.

    /**
     * Opens the saved adventure selection screen.
     * Allows the player to choose an adventure to continue.
     */
    public void continueGame() {
        showSaveSelection();
    }

    /**
     * Checks whether a saved adventure is available.
     *
     * @return true if Save and Continue is enabled and a saved adventure
     *         exists, false otherwise
     */
    public boolean hasSavedGame() {
        return settings.isSaveContinueEnabled()
            && controller.hasSavedGame();
    }

    // ==========================================
    // QUIT ADVENTURE
    // ==========================================
    /**
     * Ends the current adventure after player confirmation.
     * Records the player's current statistics in the leaderboard,
     * removes the saved adventure, resets the session, and returns
     * to the main menu.
     */
    public void quitAdventure() {

        if (controller.getGame().getPlayer() == null
                || !controller.getGame().isRunning()) {
            return;
        }

        boolean confirmed = Ui.confirm(
            this,
            "QUIT ADVENTURE",
            "Are you sure you want to quit this adventure?\n\n"
                + "Your current stats will be recorded in the "
                + "leaderboard, and your saved adventure will "
                + "be deleted.",
            "QUIT ADVENTURE",
            "KEEP PLAYING"
        );

        if (!confirmed) {
            return;
        }

        // Display the player's final statistics before ending the adventure.
        gameplay.showQuitStatsDialog();

        // Record the player's final statistics in the leaderboard.
        controller.quitGame();

        // Reset the current session and return to the main menu.
        controller.resetSession();

        showMenu();
    }


    // ==========================================
    // RETURN TO MENU
    // ==========================================

    /**
     * Saves progress when enabled and returns to the menu.
     * This does not submit the adventure to the leaderboard.
     */
    public void endSession() {

        if (controller.getGame().getPlayer() != null
                && controller.getGame().isRunning()
                && settings.isSaveContinueEnabled()) {

            if (!controller.saveGame()) {
                Ui.message(this,
                    "Progress could not be saved. "
                    + "You will remain in the game.");
                return;
            }
        }

        controller.resetSession();
        showMenu();
    }

    // ==========================================
    // GENERAL
    // ==========================================

    /**
     * Displays a message dialog containing the specified message.
     *
     * @param message the message to display
     */
    public void showMessage(String message) {
        Ui.message(this, message);
    }

    /**
     * Initiates the application exit process.
     * Delegates the closing operation to closeApplication().
     */
    public void exitApplication() {
        closeApplication();
    }




    
    /**
     * Handles the application closing process.
     * Checks whether an adventure is active and presents the appropriate
     * exit options based on whether Save and Continue is enabled.
     * Allows the player to save and exit, exit without saving,
     * or continue playing.
     */
    private void closeApplication() {

        if (controller.getGame().getPlayer() != null
                && controller.getGame().isRunning()) {

            int choice;

            if (settings.isSaveContinueEnabled()) {

                choice = showExitDialog(
                    new String[]{
                        "SAVE AND EXIT",
                        "EXIT WITHOUT SAVING",
                        "KEEP PLAYING"
                    }
                );

                if (choice == 0) {

                    // Save the current adventure for future continuation.
                    // Do not record it in the leaderboard yet.
                    if (!controller.saveGame()) {
                        Ui.message(
                            this,
                            "Your game could not be saved. Please try again."
                        );
                        return;
                    }

                } else if (choice == 1) {

                    // Record the current adventure without deleting
                    // an existing saved adventure.
                    controller.quitGameWithoutDeletingSave();

                } else {
                    return;
                }

            } else {

                choice = showExitDialog(
                    new String[]{
                        "EXIT WITHOUT SAVING",
                        "KEEP PLAYING"
                    }
                );

                if (choice != 0) {
                    return;
                }

                // Record the player's final statistics.
                controller.quitGameWithoutDeletingSave();
            }
        }

        dispose();
    }
 

    /**
     * Displays a custom-styled application exit dialog.
     *
     * @param options the available exit options
     * @return the index of the selected option, or -1 if the dialog is closed
     */
    private int showExitDialog(String[] options) {

        JDialog dialog = new JDialog(
            this,
            "",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        int[] choice = {-1};

        JPanel root = new JPanel(new BorderLayout(0, 22));
        root.setBackground(Ui.CREAM);
        root.setBorder(
            BorderFactory.createEmptyBorder(24, 26, 24, 26)
        );

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Ui.DARK);
        header.setBorder(
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        );

        JLabel heading = new JLabel("GAME EXIT");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(Ui.PINK);

        header.add(heading, BorderLayout.CENTER);

        // BUTTONS
        JPanel buttons = new JPanel(
            new GridLayout(1, options.length, 12, 0)
        );
        buttons.setOpaque(false);

        for (int i = 0; i < options.length; i++) {

            final int selected = i;

            JButton button = i == 0
                ? Ui.button(options[i])
                : Ui.secondaryButton(options[i]);

            button.setPreferredSize(new Dimension(200, 48));

            button.addActionListener(e -> {
                choice[0] = selected;
                dialog.dispose();
            });

            buttons.add(button);
        }

        root.add(header, BorderLayout.NORTH);
        root.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setResizable(false);

        // Give the header and buttons enough vertical space.
        dialog.setSize(options.length == 3 ? 760 : 560, 260);
        dialog.setMinimumSize(new Dimension(
            options.length == 3 ? 760 : 560, 260
        ));

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return choice[0];
    }



    // ==========================================
    // HOW TO PLAY
    // ==========================================

    /**
     * Displays the How To Play screen before starting an adventure.
     * Temporarily stores the player's name so it can be used after
     * the player finishes viewing the instructions.
     *
     * @param playerName the name of the player starting a new adventure
     */
    public void showHowToPlay(String playerName) {
        pendingPlayerName = playerName;
        cards.show(root, "howToPlay");
    }

    // Opens the instructions from the main menu.

    /**
     * Displays the How To Play screen when accessed from the main menu.
     * Clears any previously stored player name.
     */
    public void showHowToPlay() {
        pendingPlayerName = null;
        cards.show(root, "howToPlay");
    }

    // Called when the player clicks LET'S PLAY.

    /**
     * Handles the player's action after viewing the instructions.
     * Starts a new adventure if a player name is pending;
     * otherwise, returns to the main menu.
     */
    public void startAdventureAfterInstructions() {

        if (pendingPlayerName != null) {
            String name = pendingPlayerName;
            pendingPlayerName = null;
            startGame(name);
        } else {
            showMenu();
        }
    }

    // Handles the BACK button.

    /**
     * Handles navigation when the player clicks the BACK button
     * on the How To Play screen.
     * Returns to the player setup screen if a player name is pending;
     * otherwise, returns to the main menu.
     */
    public void backFromHowToPlay() {

        if (pendingPlayerName != null) {
            pendingPlayerName = null;
            showSetup();
        } else {
            showMenu();
        }
    }

    /**
     * Finishes a completed adventure and returns to the main menu.
     * The final player record has already been handled by GameController.
     */
    public void finishCompletedAdventure() {
        controller.resetSession();
        showMenu();
    }
}
