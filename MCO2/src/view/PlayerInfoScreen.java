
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

    /** The panel that contains the courier's navigation and statistics cards. */
    private final JPanel details = new JPanel(new GridBagLayout());

    /** Tracks the position of each statistic card in the grid. */
    private int cardIndex = 0;

    /**
     * Constructs the player information screen.
     * Initializes the profile layout, header, and details container,
     * then loads the current player information.
     *
     * @param c the game controller used to access game and player data
     */
    PlayerInfoScreen(GameController c) {
        this.c = c;

        setLayout(new BorderLayout(12, 12));
        setBackground(Ui.CREAM);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));

        header.add(Ui.eyebrow("YOUR CHARACTER"));
        header.add(Box.createVerticalStrut(3));
        header.add(Ui.heading("Courier Profile"));

        add(header, BorderLayout.NORTH);

        details.setBackground(Ui.CREAM);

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
        cardIndex = 0;

        Player p = c.getGame().getPlayer();

        if (p == null) {
            details.add(Ui.heading("No courier yet"));
        } else {

            // COURIER IDENTITY CARD
            JPanel identity = Ui.darkCard();
            identity.setLayout(new BorderLayout(18, 0));
            identity.setBorder(new EmptyBorder(
                16, 20, 16, 20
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
            avatar.setHorizontalAlignment(
                SwingConstants.CENTER
            );

            avatar.setPreferredSize(new Dimension(65, 65));

            JPanel identityDetails = new JPanel();
            identityDetails.setOpaque(false);
            identityDetails.setLayout(new BoxLayout(
                identityDetails, BoxLayout.Y_AXIS
            ));

            JLabel eyebrow = Ui.eyebrow("YOUR COURIER");
            eyebrow.setForeground(Ui.PINK);

            JLabel name = new JLabel(p.getName());
            name.setFont(new Font(
                "Segoe UI", Font.BOLD, 23
            ));
            name.setForeground(Color.WHITE);

            JLabel rank = new JLabel(
                p.getStarRank() + "-STAR COURIER"
            );
            rank.setFont(new Font(
                "Segoe UI", Font.BOLD, 11
            ));
            rank.setForeground(Ui.PINK);

            identityDetails.add(eyebrow);
            identityDetails.add(Box.createVerticalStrut(4));
            identityDetails.add(name);
            identityDetails.add(Box.createVerticalStrut(3));
            identityDetails.add(rank);

            identity.add(avatar, BorderLayout.WEST);
            identity.add(identityDetails, BorderLayout.CENTER);

            addGridCard(identity, 3, 0);
            cardIndex = 1;
            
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

            // REMAINING SPACE
            GridBagConstraints filler = new GridBagConstraints();
            filler.gridx = 0;
            filler.gridy = (cardIndex + 2) / 3;
            filler.gridwidth = 3;
            filler.weightx = 1;
            filler.weighty = 1;
            filler.fill = GridBagConstraints.BOTH;

            details.add(Box.createGlue(), filler);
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
            13, 16, 13, 16
        ));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(
            text, BoxLayout.Y_AXIS
        ));

        JLabel heading = Ui.eyebrow(title);

        JLabel number = new JLabel(value);
        number.setFont(new Font(
            "Segoe UI", Font.BOLD, 18
        ));
        number.setForeground(Ui.DARK);

        text.add(heading);
        text.add(Box.createVerticalStrut(7));
        text.add(number);

        card.add(text, BorderLayout.CENTER);

        addGridCard(card, 1, cardIndex % 3);
        cardIndex++;
    }

    /**
     * Adds a card to the profile grid using the specified column span.
     * Keeps the cards aligned and prevents them from stretching
     * unnecessarily across the available vertical space.
     *
     * @param card the card to add to the profile
     * @param columnSpan the number of columns occupied by the card
     * @param column the starting column of the card
     */
    private void addGridCard(
        JPanel card,
        int columnSpan,
        int column
    ) {

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = column;
        gbc.gridy = cardIndex == 0
            ? 0
            : (cardIndex + 2) / 3;

        if (cardIndex == 0) {
            gbc.gridy = 0;
        }

        gbc.gridwidth = columnSpan;
        gbc.weightx = columnSpan;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(0, 0, 12, 12);

        card.setPreferredSize(
            new Dimension(250, 105)
        );

        details.add(card, gbc);
    }
}
