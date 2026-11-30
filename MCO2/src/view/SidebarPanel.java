
package view;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

/**
 * Displays the game's sidebar navigation menu.
 * Provides buttons for accessing the world, inventory, delivery orders,
 * candy search, player profile, and main menu screens.
 * Highlights the currently selected navigation option.
 * @author Katelyn and Shaira
 * @version 3.0 
*/
public class SidebarPanel extends JPanel {

    /** Stores the navigation buttons using their labels as keys. */
    private final Map<String, JButton> buttons =
        new LinkedHashMap<>();

    /** Panel containing the game's navigation buttons. */
    private final JPanel navigationPanel =
        new JPanel(new GridLayout(6, 1, 0, 9));

    /** Button used to exit or return to Travel mode. */
    private final JButton travelButton =
        new JButton("EXIT TRAVEL");

    /** Tracks whether the player is currently in Travel mode. */
    private boolean travelMode = true;

    /**
     * Constructs the sidebar navigation panel.
     * Initializes the navigation buttons, assigns their corresponding
     * actions, and sets the World section as the initially active screen.
     *
     * @param game the game panel that provides the navigation actions
     */
    public SidebarPanel(GamePanel game) {
        setLayout(new BorderLayout(0, 12));
        setBackground(Ui.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
            14, 12, 14, 12
        ));

        navigationPanel.setOpaque(false);

        addNav("WORLD", "✦", game::showWorld);
        addNav("INVENTORY", "▦", game::showInventory);
        addNav("ORDERS", "▤", game::showOrders);
        addNav("SEARCH CANDIES", "⌕", game::showSearch);
        addNav("PROFILE", "◎", game::showProfile);
        addNav("MAIN MENU", "←", game::returnToMenu);

        // Configure the Travel mode button.
        travelButton.setFont(new Font(
            "Segoe UI", Font.BOLD, 10
        ));
        travelButton.setForeground(Color.WHITE);
        travelButton.setBackground(Ui.BERRY);
        travelButton.setOpaque(true);
        travelButton.setFocusPainted(false);
        travelButton.setBorder(BorderFactory.createEmptyBorder(
            8, 10, 8, 10
        ));
        travelButton.setCursor(Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        ));

        // Switches between Travel mode and the navigation menu.
        travelButton.addActionListener(e -> {
            if (travelMode) {
                game.exitTravelMode();
            } else {
                game.returnToTravelMode();
            }
        });

        add(travelButton, BorderLayout.NORTH);
        add(navigationPanel, BorderLayout.CENTER);

        setActive("WORLD");

        // Initially hides the navigation options during Travel mode.
        setTravelMode(true);
    }

    /**
     * Returns the button used to switch between Travel mode
     * and the navigation menu.
     *
     * @return the Travel mode button
     */
    public JButton getTravelButton() {
        return travelButton;
    }

    /**
     * Creates and adds a navigation button to the sidebar.
     * Configures the button's appearance and associates it with the
     * specified action. When clicked, the action is executed and the
     * corresponding navigation button is highlighted.
     *
     * @param label the text identifying the navigation option
     * @param icon the symbol displayed alongside the navigation label
     * @param action the action executed when the button is clicked
     */
    private void addNav(
        String label,
        String icon,
        Runnable action
    ) {
        JButton button = new JButton(
            "<html><div style='text-align:left;'>"
            + "<span style='font-size:17px;'>"
            + icon
            + "</span>&nbsp;&nbsp;"
            + label
            + "</div></html>"
        );

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font(
            "Segoe UI", Font.BOLD, 11
        ));
        button.setForeground(new Color(218, 207, 225));
        button.setBackground(Ui.SURFACE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(
            14, 15, 14, 10
        ));
        button.setCursor(Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        ));

        button.addActionListener(e -> {
            action.run();
            setActive(label);
        });

        buttons.put(label, button);
        navigationPanel.add(button);
    }

    /**
     * Updates the sidebar according to the current game mode.
     * Hides the sidebar during Travel mode and displays
     * the navigation options when Travel mode is exited.
     * Also updates the Travel mode button's label.
     *
     * @param travelMode true if the player is in Travel mode;
     *                   false if the navigation menu is displayed
     */
    public void setTravelMode(boolean travelMode) {
        this.travelMode = travelMode;

        navigationPanel.setVisible(!travelMode);
        setVisible(!travelMode);

        travelButton.setText(
            travelMode ? "EXIT TRAVEL" : "RETURN TO TRAVEL"
        );

        revalidate();
        repaint();
    }

    /**
     * Updates the appearance of the sidebar navigation buttons.
     * Highlights the button matching the specified label and restores
     * the default styling of all other navigation buttons.
     *
     * @param active the label of the navigation option to highlight
     */
    public void setActive(String active) {
        for (Map.Entry<String, JButton> entry
                : buttons.entrySet()) {

            boolean selected =
                entry.getKey().equals(active);

            JButton button = entry.getValue();

            button.setBackground(
                selected ? Ui.BERRY : Ui.SURFACE
            );

            button.setForeground(
                selected ? Color.WHITE
                    : new Color(218, 207, 225)
            );
        }
    }
}
