
package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import controller.GameController;
import model.Player;

/**
 * Displays the courier's profile and current adventure statistics.
 * Shows the player's identity, experience, star rank, steps taken,
 * inventory capacity, world size, current location, and movement abilities.
 * @author Katelyn and Shaira
 * @version 3.0 
*/ 
class PlayerInfoScreen extends JPanel {

    /** The game controller used to retrieve player and game information. */
    private final GameController c;

    /** The panel that contains the courier's profile and statistics cards. */
    private final JPanel details = new JPanel();

    /**
     * Constructs the player information screen.
     * Initializes the profile layout, header, and details container,
     * then loads the current player information.
     *
     * @param c the game controller used to access game and player data
     */
    PlayerInfoScreen(GameController c) {
        this.c = c;

        setLayout(new BorderLayout(18, 18));
        setBackground(Ui.CREAM);
        setBorder(new EmptyBorder(25, 28, 25, 28));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));

        header.add(Ui.eyebrow("YOUR CHARACTER"));
        header.add(Box.createVerticalStrut(5));
        header.add(Ui.heading("Courier Profile"));

        add(header, BorderLayout.NORTH);

        details.setBackground(Ui.CREAM);
        details.setLayout(new GridLayout(0, 2, 14, 14));

        add(details, BorderLayout.CENTER);

        refresh();
    }

    /**
     * Refreshes the courier profile and displayed statistics.
     * Clears the existing details and retrieves the current player
     * from the game. If no player exists, displays a placeholder message.
     * Otherwise, updates the identity card and individual statistic cards.
     */
    public void refresh() {
        details.removeAll();

        Player p = c.getGame().getPlayer();

        if (p == null) {
            details.add(Ui.heading("No courier yet"));
        } else {

            // COURIER IDENTITY CARD
            JPanel identity = Ui.darkCard();
            identity.setLayout(new BoxLayout(
                identity, BoxLayout.Y_AXIS
            ));

            JLabel avatar = new JLabel(
                p.getName().isEmpty()
                    ? "?"
                    : p.getName().substring(0, 1).toUpperCase()
            );

            avatar.setFont(new Font(
                "Segoe UI", Font.BOLD, 38
            ));
            avatar.setForeground(Ui.PINK);

            JLabel name = new JLabel(p.getName());
            name.setFont(new Font(
                "Segoe UI", Font.BOLD, 24
            ));
            name.setForeground(Color.WHITE);

            JLabel rank = new JLabel(
                p.getStarRank() + "-STAR"
            );
            rank.setFont(new Font(
                "Segoe UI", Font.BOLD, 11
            ));
            rank.setForeground(Ui.PINK);

            identity.add(avatar);
            identity.add(Box.createVerticalStrut(10));
            identity.add(name);
            identity.add(Box.createVerticalStrut(5));
            identity.add(rank);

            details.add(identity);

            // EXPERIENCE
            addStat("TOTAL EXPERIENCE",
                p.getTotalXP() + " XP");

            // STAR RANK
            addStat("STAR RANK",
                String.valueOf(p.getStarRank()));

            // NEXT RANK
            addStat("XP TO NEXT RANK",
                String.valueOf(p.getXPNeededForNextRank()));

            // TOTAL STEPS
            addStat("TOTAL STEPS",
                String.valueOf(p.getTotalSteps()));

            // INVENTORY
            addStat("INVENTORY",
                p.getInventory().getCandyCount()
                + " / " + p.getInventory().getCapacity());

            // WORLD SIZE
            addStat("WORLD SIZE",
                c.getGame().getWorld().getGridSize()
                + " × "
                + c.getGame().getWorld().getGridSize());

            // CURRENT LOCATION
            addStat("CURRENT LOCATION",
                "Row " + (p.getRow() + 1)
                + ", Column " + (p.getColumn() + 1));

            // DIAGONAL MOVEMENT
            addStat("DIAGONAL MOVEMENT",
                p.canMoveDiagonally()
                ? "Unlocked"
                : "Locked");

            // DAY NUMBER
            addStat("DAY NUMBER",
                "Day " + c.getGame().getDayNum());

        }

        details.revalidate();
        details.repaint();
    }

    /**
     * Creates and adds a statistic card to the details panel.
     * Each card displays a descriptive heading and its corresponding value.
     *
     * @param title the title describing the statistic
     * @param value the value to display for the statistic
     */
    private void addStat(
        String title,
        String value
    ) {
        JPanel card = Ui.card();
        card.setLayout(new BorderLayout());

        card.setBorder(new EmptyBorder(
            20, 22, 20, 22
        ));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(
            text, BoxLayout.Y_AXIS
        ));

        JLabel heading = Ui.eyebrow(title);

        JLabel number = new JLabel(value);
        number.setFont(new Font(
            "Segoe UI", Font.BOLD, 19
        ));
        number.setForeground(Ui.DARK);

        text.add(heading);
        text.add(Box.createVerticalStrut(9));
        text.add(number);

        card.add(text, BorderLayout.CENTER);

        details.add(card);
    }
}
