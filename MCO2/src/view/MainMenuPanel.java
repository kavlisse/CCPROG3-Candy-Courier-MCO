
package view;

import java.awt.*;
import javax.swing.*;

/**
 * Displays the main menu and links the player to the available screens.
 * Provides navigation options for starting or continuing an adventure,
 * viewing the leaderboard, accessing instructions and settings,
 * and exiting the game.
 *
 * @author Katelyn and Shaira
 * @version 1.1
 */
public class MainMenuPanel extends JPanel {

    /** The main application frame used for screen navigation and game operations. */
    private final MainFrame frame;

    /** The button used to continue a previously saved adventure. */
    private final JButton continueButton;

    /**
     * Constructs the main menu panel and initializes its components.
     * Sets up the menu layout, navigation buttons, and background decoration.
     *
     * @param frame the main application frame used to navigate between screens
     */
    public MainMenuPanel(MainFrame frame) {
        this.frame = frame;

        setLayout(new GridBagLayout());
        setBackground(Ui.BACKGROUND);

        JPanel card = Ui.darkCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(570, 710));

        JLabel decoration = new JLabel(
            "🍬     ✦     🍓     ✦     🍬"
        );
        decoration.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 31));
        decoration.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel eyebrow = Ui.eyebrow("A LITTLE WORLD OF SWEET ADVENTURES");
        eyebrow.setAlignmentX(Component.CENTER_ALIGNMENT);
        eyebrow.setForeground(Ui.PINK);

        JLabel title = new JLabel("CANDY COURIER");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 37));

        JLabel subtitle = new JLabel(
            "Collect sweets. Complete orders. Explore."
        );
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setForeground(new Color(202, 185, 207));
        subtitle.setFont(Ui.BODY);

        JLabel tagline = new JLabel(
            "Your next sweet adventure starts here."
        );
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        tagline.setForeground(Ui.PINK);
        tagline.setFont(Ui.SMALL);

        JButton start = Ui.button("START ADVENTURE  →");
        continueButton = Ui.secondaryButton("CONTINUE ADVENTURE");
        JButton scores = Ui.secondaryButton("LEADERBOARD");
        JButton howToPlay = Ui.secondaryButton("HOW TO PLAY");
        JButton settings = Ui.secondaryButton("SETTINGS");
        JButton exit = Ui.darkButton("EXIT GAME");

        for (JButton button : new JButton[]{
                start, continueButton, scores,
                howToPlay, settings, exit}) {

            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setMaximumSize(new Dimension(340, 46));
            button.setPreferredSize(new Dimension(340, 46));
        }

        card.add(Box.createVerticalGlue());
        card.add(decoration);
        card.add(Box.createVerticalStrut(20));
        card.add(eyebrow);
        card.add(Box.createVerticalStrut(10));
        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(8));
        card.add(tagline);
        card.add(Box.createVerticalStrut(32));
        card.add(start);
        card.add(Box.createVerticalStrut(10));
        card.add(continueButton);
        card.add(Box.createVerticalStrut(10));
        card.add(scores);
        card.add(Box.createVerticalStrut(10));
        card.add(howToPlay);
        card.add(Box.createVerticalStrut(10));
        card.add(settings);
        card.add(Box.createVerticalStrut(10));
        card.add(exit);
        card.add(Box.createVerticalGlue());

        start.addActionListener(e -> {
            if (frame.hasSavedGame()) {
                boolean replaceSave = Ui.confirm(
                    this,
                    "START A NEW ADVENTURE",
                    "Starting a new adventure will replace your saved progress.",
                    "START NEW GAME",
                    "CANCEL"
                );

                if (!replaceSave) {
                    return;
                }
            }

            frame.showSetup();
        });

        continueButton.addActionListener(e -> frame.continueGame());
        scores.addActionListener(e -> frame.showLeaderboard());
        howToPlay.addActionListener(e -> frame.showHowToPlay());
        settings.addActionListener(e -> frame.showSettings());
        exit.addActionListener(e -> frame.exitApplication());

        add(card);
        refreshButtons();
    }

    /**
     * Updates the visibility and availability of the Continue Adventure button.
     * Hides the button when Save and Continue is disabled and disables it
     * when no saved adventure is available.
     */
    public void refreshButtons() {
        continueButton.setVisible(frame.isSaveContinueEnabled());
        continueButton.setEnabled(frame.hasSavedGame());
        revalidate();
        repaint();
    }

    /**
     * Paints decorative background shapes on the main menu.
     * Uses antialiasing to render the circular decorations smoothly.
     *
     * @param g the Graphics context used for drawing the component
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(new Color(190, 91, 143, 30));
        g2.fillOval(-100, -100, 340, 340);

        g2.setColor(new Color(183, 161, 230, 25));
        g2.fillOval(
            getWidth() - 220,
            getHeight() - 230,
            380, 380
        );

        g2.dispose();
    }
}
