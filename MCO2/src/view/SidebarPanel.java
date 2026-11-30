
package view;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

/**
 * Displays the game's sidebar navigation menu.
 * Provides buttons for accessing the world, inventory, delivery orders,
 * factory search, player profile, and main menu screens.
 * Highlights the currently selected navigation option.
 */
public class SidebarPanel extends JPanel {

    /** Stores the navigation buttons using their labels as keys. */
    private final Map<String, JButton> buttons =
        new LinkedHashMap<>();

    /**
     * Constructs the sidebar navigation panel.
     * Initializes the navigation buttons, assigns their corresponding
     * actions, and sets the World section as the initially active screen.
     *
     * @param game the game panel that provides the navigation actions
     */
    public SidebarPanel(GamePanel game) {
        setLayout(new GridLayout(6, 1, 0, 9));
        setBackground(Ui.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
            14, 12, 14, 12
        ));

        addNav("WORLD", "✦", game::showWorld);
        addNav("INVENTORY", "▦", game::showInventory);
        addNav("ORDERS", "▤", game::showOrders);
        addNav("FIND FACTORIES", "⌕", game::showSearch);
        addNav("PROFILE", "◎", game::showProfile);
        addNav("MAIN MENU", "←", game::returnToMenu);

        setActive("WORLD");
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
        add(button);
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
