
package view;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

import controller.*;
import model.*;
import persistence.LeaderboardFileHandler;
import persistence.SettingsFileHandler;

public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final GameController controller;
    private final GamePanel gameplay;
    private final LeaderboardPanel leaderboard;
    private final MainMenuPanel menu;
    private final SettingsPanel settingsPanel;
    private final SaveSelectionPanel saveSelection;

    private final AppSettings settings;
    private final SettingsFileHandler settingsFileHandler;

    private final HowToPlayPanel howToPlay;
    private String pendingPlayerName;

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

    public GameController getController() {
        return controller;
    }

    public AppSettings getSettings() {
        return settings;
    }

    public boolean isSaveContinueEnabled() {
        return settings.isSaveContinueEnabled();
    }

    // ==========================================
    // NAVIGATION
    // ==========================================

    public void showMenu() {
        menu.refreshButtons();
        cards.show(root, "menu");
    }

    public void refreshMenuButtons() {
        menu.refreshButtons();
    }

    public void showSetup() {
        cards.show(root, "setup");
    }

    public void showSettings() {
        cards.show(root, "settings");
    }

    public void showLeaderboard() {
        leaderboard.refreshLeaderboard();
        cards.show(root, "leaderboard");
    }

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
    public void continueGame() {
        showSaveSelection();
    }

    public boolean hasSavedGame() {
        return settings.isSaveContinueEnabled()
            && controller.hasSavedGame();
    }

    // ==========================================
    // QUIT ADVENTURE
    // ==========================================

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

        controller.quitGame();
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

    public void showMessage(String message) {
        Ui.message(this, message);
    }

    public void exitApplication() {
        closeApplication();
    }


    private void closeApplication() {

        boolean activeGame =
            controller.getGame().getPlayer() != null
            && controller.getGame().isRunning();

        // No active adventure: simply close the application.
        if (!activeGame) {
            dispose();
            return;
        }

        if (settings.isSaveContinueEnabled()) {

            String[] options = {
                "SAVE AND EXIT",
                "EXIT WITHOUT SAVING",
                "KEEP PLAYING"
            };

            int choice = JOptionPane.showOptionDialog(
                this,
                "Would you like to save your current adventure before exiting?\n\n"
                    + "Your progress will be lost if you exit without saving.",
                "EXIT CANDY COURIER",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == 0) {

                // Save the game and update leaderboard.
                if (!controller.saveGame()) {
                    Ui.message(
                        this,
                        "Your game could not be saved. Please try again."
                    );
                    return;
                }

                dispose();

            } else if (choice == 1) {

                // Do not save or update the leaderboard.
                dispose();

            } else {
                // Keep playing or close the dialog.
                return;
            }

        } else {

            String[] options = {
                "EXIT WITHOUT SAVING",
                "KEEP PLAYING"
            };

            int choice = JOptionPane.showOptionDialog(
                this,
                "Save and Continue is disabled.\n\n"
                    + "Your current unsaved progress will be lost.",
                "EXIT CANDY COURIER",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == 0) {
                dispose();
            }
        }
    }


    // ==========================================
    // HOW TO PLAY
    // ==========================================

    public void showHowToPlay(String playerName) {
        pendingPlayerName = playerName;
        cards.show(root, "howToPlay");
    }

    // Opens the instructions from the main menu.
    public void showHowToPlay() {
        pendingPlayerName = null;
        cards.show(root, "howToPlay");
    }

    // Called when the player clicks LET'S PLAY.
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
    public void backFromHowToPlay() {

        if (pendingPlayerName != null) {
            pendingPlayerName = null;
            showSetup();
        } else {
            showMenu();
        }
    }

}
