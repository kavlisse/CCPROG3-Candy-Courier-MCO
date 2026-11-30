
package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Player;

/**
 * Displays the player's current adventure information and statistics.
 * Shows the player's name, star rank, experience points, progress toward
 * the next rank, inventory capacity, current day, and total steps taken.
 *
 * @author Katelyn and Shaira
 * @version 3.0
 */
public class PlayerInfoPanel extends JPanel {

    /** Label displaying the player's name. */
    private final JLabel nameLabel = new JLabel("COURIER");

    /** Label displaying the player's current star rank. */
    private final JLabel rankLabel = new JLabel("RANK 0");

    /** Label displaying the player's total accumulated experience points. */
    private final JLabel xpLabel = new JLabel("0 XP");

    /** Label displaying the experience points needed for the next rank. */
    private final JLabel nextRankLabel = new JLabel("0 XP NEEDED");

    /** Label displaying the current inventory count and maximum capacity. */
    private final JLabel inventoryLabel = new JLabel("0 / 0");

    /** Label displaying the current in-game day. */
    private final JLabel dayLabel = new JLabel("DAY 1");

    /** Label displaying the player's total number of steps. */
    private final JLabel stepsLabel = new JLabel("0 STEPS");

    /**
     * Constructs the player information panel.
     * Initializes the player's identity section and statistics display,
     * arranging them into a horizontal layout.
     */
    public PlayerInfoPanel() {
        setLayout(new BorderLayout(20, 0));
        setBackground(Ui.BACKGROUND);
        setBorder(new EmptyBorder(13, 22, 13, 22));

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(
            identity, BoxLayout.Y_AXIS
        ));

        JLabel eyebrow = Ui.eyebrow("YOUR ADVENTURE");
        eyebrow.setForeground(Ui.PINK);

        nameLabel.setFont(new Font(
            "Segoe UI", Font.BOLD, 16
        ));
        nameLabel.setForeground(Color.WHITE);

        identity.add(eyebrow);
        identity.add(Box.createVerticalStrut(3));
        identity.add(nameLabel);

        JPanel stats = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 20, 0)
        );
        stats.setOpaque(false);

        stats.add(makeStat("RANK", rankLabel));
        stats.add(makeStat("EXPERIENCE", xpLabel));
        stats.add(makeStat("NEXT RANK", nextRankLabel));
        stats.add(makeStat("INVENTORY", inventoryLabel));
        stats.add(makeStat("DAY", dayLabel));
        stats.add(makeStat("STEPS", stepsLabel));

        add(identity, BorderLayout.WEST);
        add(stats, BorderLayout.EAST);
    }

    /**
     * Creates a statistics component containing a title and its value.
     * Arranges the title above the corresponding value using a vertical layout.
     *
     * @param title the heading describing the statistic
     * @param value the label displaying the statistic's current value
     * @return a JPanel containing the formatted statistic
     */
    private JPanel makeStat(String title, JLabel value) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(
            panel, BoxLayout.Y_AXIS
        ));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font(
            "Segoe UI", Font.BOLD, 9
        ));
        heading.setForeground(Ui.MUTED);

        value.setFont(new Font(
            "Segoe UI", Font.BOLD, 12
        ));
        value.setForeground(Color.WHITE);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(5));
        panel.add(value);

        return panel;
    }

    /**
     * Updates the displayed player information and adventure statistics.
     * If the player is null, resets the player-related labels to their
     * default values. Otherwise, retrieves the latest information from
     * the player object and updates the corresponding labels.
     *
     * @param p the player whose information will be displayed, or null
     * @param day the current in-game day
     */
    public void refresh(Player p, int day) {
        if (p == null) {
            nameLabel.setText("COURIER");
            rankLabel.setText("RANK 0");
            xpLabel.setText("0 XP");
            nextRankLabel.setText("0 XP NEEDED");
            inventoryLabel.setText("0 / 0");
            dayLabel.setText("DAY " + day);
            stepsLabel.setText("0 STEPS");
            return;
        }

        nameLabel.setText(p.getName());
        rankLabel.setText("RANK " + p.getStarRank());
        xpLabel.setText(p.getTotalXP() + " XP");

        nextRankLabel.setText(
            p.getXPNeededForNextRank() + " XP"
        );

        inventoryLabel.setText(
            p.getInventory().getCandyCount()
            + " / "
            + p.getInventory().getCapacity()
        );

        dayLabel.setText("DAY " + day);
        stepsLabel.setText(p.getTotalSteps() + " STEPS");
    }
}
