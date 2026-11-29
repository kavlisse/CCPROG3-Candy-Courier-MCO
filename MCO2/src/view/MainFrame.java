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
 * Main application window. Manages navigation between the GUI screens
 * and keeps optional feature settings separate from the core game model.
 */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final GameController controller;
    private final GamePanel gameplay;
    private final LeaderboardPanel leaderboard;
    private final MainMenuPanel menu;
    private final SettingsPanel settingsPanel;

    private final AppSettings settings;
    private final SettingsFileHandler settingsFileHandler;

    public MainFrame() {
        super("Candy Courier");

        settingsFileHandler = new SettingsFileHandler("settings.properties");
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

        root.add(menu, "menu");
        root.add(setup, "setup");
        root.add(gameplay, "game");
        root.add(leaderboard, "leaderboard");
        root.add(settingsPanel, "settings");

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

    public void showMenu() {
        menu.refreshButtons();
        cards.show(root, "menu");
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

    public void updateSettings(boolean useAppendixFiles,
                               boolean enableSaveContinue) {
        settings.setAppendixFileIOEnabled(useAppendixFiles);
        settings.setSaveContinueEnabled(enableSaveContinue);

        if (!settingsFileHandler.saveSettings(settings)) {
            Ui.message(this,
                "Settings could not be saved. The current selections will "
                + "remain active until the application closes.");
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
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(760, 430));

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            "Appendix E - Visual Notes",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    public void startGame(String name) {
        controller.startGame(name, settings.isAppendixFileIOEnabled());

        if (settings.isAppendixFileIOEnabled()
                && !controller.getAppendixDataStatus().contains("successfully")) {
            Ui.message(this, controller.getAppendixDataStatus());
        }

        gameplay.refreshAll();
        gameplay.showWorld();
        cards.show(root, "game");
    }

    public void showMessage(String message) {
        Ui.message(this, message);
    }

    /**
     * Saves an active game before closing when Save and Continue is enabled.
     * If the option is disabled, the player is asked to exit without saving.
     */
    public void exitApplication() {
        closeApplication();
    }

    private void closeApplication() {
        if (controller.getGame().getPlayer() != null
                && controller.getGame().isRunning()) {

            if (settings.isSaveContinueEnabled()) {
                boolean confirmed = Ui.confirm(
                    this,
                    "SAVE AND EXIT",
                    "Save your progress and exit? You can continue this adventure "
                        + "from the main menu next time.",
                    "SAVE AND EXIT",
                    "KEEP PLAYING"
                );

                if (!confirmed) {
                    return;
                }

                if (!controller.saveGame()) {
                    Ui.message(this,
                        "Your game could not be saved. Please try again.");
                    return;
                }
            } else {
                boolean confirmed = Ui.confirm(
                    this,
                    "EXIT WITHOUT SAVING",
                    "Save and Continue is disabled. Exiting now will discard "
                        + "the current adventure.",
                    "EXIT WITHOUT SAVING",
                    "KEEP PLAYING"
                );

                if (!confirmed) {
                    return;
                }
            }
        }

        dispose();
    }

    public boolean hasSavedGame() {
        return settings.isSaveContinueEnabled() && controller.hasSavedGame();
    }

    public void continueGame() {
        if (!settings.isSaveContinueEnabled()) {
            Ui.message(this, "Save and Continue is currently disabled in Settings.");
            return;
        }

        if (!controller.loadSavedGame()) {
            Ui.message(this,
                "No valid saved game was found. Start a new adventure instead.");
            return;
        }

        gameplay.refreshAll();
        gameplay.showWorld();
        cards.show(root, "game");
    }

    public void endSession() {
        controller.quitGame();
        dispose();

        SwingUtilities.invokeLater(() ->
            new MainFrame().setVisible(true)
        );
    }
}
