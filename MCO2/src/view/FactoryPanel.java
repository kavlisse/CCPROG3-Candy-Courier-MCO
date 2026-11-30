
package view;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import controller.GameController;
import model.Factory;
import model.Candy;

/**
 * Displays the contents of a candy factory and allows the player
 * to select and collect multiple candies from its production grid.
 * Also displays the player's current inventory capacity and
 * updates the factory's production grid after collecting candies.
 *
 * @author Katelyn and Shaira
 * @version 3.0
 */
public class FactoryPanel {

    /**
     * Private constructor to prevent the creation of FactoryPanel
     * instances since this class only provides a static dialog method.
     */
    private FactoryPanel() {}

    /**
     * Displays a dialog containing the factory's production grid.
     * Allows the player to select available candies, collect them
     * into their inventory, and view the remaining inventory capacity.
     *
     * @param parent the parent component used for positioning the dialog
     * @param c the game controller used to access factory and inventory operations
     * @param factory the factory whose production grid will be displayed
     */
    public static void showDialog(
        Component parent,
        GameController c,
        Factory factory
    ) {
        Candy[][] candies =
            c.getFactoryController().getProductionGrid(factory);

        if (candies == null || candies.length == 0
                || candies[0] == null) {
            Ui.message(parent, "This factory has no production grid.");
            return;
        }

        int rows = candies.length;
        int columns = candies[0].length;

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(parent),
            factory.getName(),
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(Ui.CREAM);
        root.setBorder(new EmptyBorder(22, 24, 20, 24));

        JLabel title = new JLabel(factory.getName());
        title.setFont(Ui.TITLE);
        title.setForeground(Ui.DARK);

        JLabel subtitle = new JLabel(
            "Select the candies you want to collect."
        );
        subtitle.setFont(Ui.BODY);
        subtitle.setForeground(Ui.MUTED);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        root.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);

        JPanel grid = new JPanel(
            new GridLayout(rows, columns, 9, 9)
        );
        grid.setBackground(Ui.CREAM);

        boolean[][] selected = new boolean[rows][columns];
        JButton[][] candyButtons = new JButton[rows][columns];

        JLabel inventoryStatus = new JLabel();
        inventoryStatus.setFont(Ui.SMALL);
        inventoryStatus.setForeground(Ui.DARK);

        JLabel status = new JLabel(" ");
        status.setFont(Ui.SMALL);
        status.setForeground(Ui.MUTED);

        JButton collectButton = new JButton("COLLECT SELECTED");
        collectButton.setFont(Ui.SMALL);
        collectButton.setBackground(Ui.BERRY);
        collectButton.setForeground(Color.WHITE);
        collectButton.setFocusPainted(false);
        collectButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        collectButton.setBorder(new EmptyBorder(10, 16, 10, 16));
        JButton closeButton = Ui.secondaryButton("CLOSE");

        /**
         * Updates the inventory status label with the current
         * inventory count, capacity, and number of selected candies.
         * Also enables or disables the collection button depending
         * on whether any candies have been selected.
         */
        Runnable updateStatus = () -> {
            int inventoryCount =
                c.getInventoryController().getCandyCount();

            int capacity =
                c.getInventoryController().getCapacity();

            int selectedCount = 0;

            for (int r = 0; r < rows; r++) {
                for (int col = 0; col < columns; col++) {
                    if (selected[r][col]) {
                        selectedCount++;
                    }
                }
            }

            inventoryStatus.setText(
                "INVENTORY   " + inventoryCount
                + " / " + capacity
                + "       •       "
                + selectedCount + " SELECTED"
            );

            collectButton.setEnabled(selectedCount > 0);
        };

        center.add(inventoryStatus, BorderLayout.NORTH);

        for (int r = 0; r < rows; r++) {
            for (int col = 0; col < columns; col++) {

                final int rr = r;
                final int cc = col;

                Candy candy = candies[r][col];

                JButton button = new JButton();
                button.setLayout(new BorderLayout(3, 5));
                button.setBackground(Color.WHITE);
                button.setOpaque(true);
                button.setFocusPainted(false);
                button.setCursor(Cursor.getPredefinedCursor(
                    Cursor.HAND_CURSOR
                ));

                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Ui.BORDER),
                    new EmptyBorder(9, 5, 9, 5)
                ));

                button.setPreferredSize(new Dimension(135, 95));
                candyButtons[r][col] = button;

                if (candy == null) {
                    button.setText("EMPTY");
                    button.setFont(Ui.SMALL);
                    button.setForeground(Ui.MUTED);
                    button.setBackground(new Color(242, 237, 241));
                    button.setEnabled(false);

                } else {
                    JLabel icon = new JLabel("🍬", SwingConstants.CENTER);
                    icon.setFont(new Font(
                        "Segoe UI Emoji", Font.PLAIN, 25
                    ));

                    JLabel type = new JLabel(
                        candy.getCandyType(), SwingConstants.CENTER
                    );
                    type.setFont(new Font(
                        "Segoe UI", Font.BOLD, 12
                    ));
                    type.setForeground(Ui.DARK);

                    JLabel flavor = new JLabel(
                        candy.getCandyFlavor(), SwingConstants.CENTER
                    );
                    flavor.setFont(new Font(
                        "Segoe UI", Font.PLAIN, 10
                    ));
                    flavor.setForeground(Ui.MUTED);

                    JPanel details = new JPanel();
                    details.setOpaque(false);
                    details.setLayout(new BoxLayout(
                        details, BoxLayout.Y_AXIS
                    ));

                    details.add(icon);
                    details.add(type);
                    details.add(flavor);

                    button.add(details, BorderLayout.CENTER);

                    button.addActionListener(e -> {
                        if (!selected[rr][cc]) {
                            int inventoryCount =
                                c.getInventoryController().getCandyCount();

                            int capacity =
                                c.getInventoryController().getCapacity();

                            int selectedCount = 0;

                            for (int sr = 0; sr < rows; sr++) {
                                for (int sc = 0; sc < columns; sc++) {
                                    if (selected[sr][sc]) {
                                        selectedCount++;
                                    }
                                }
                            }

                            if (selectedCount >= capacity - inventoryCount) {
                                status.setText(
                                    "Your inventory is full or has no more available slots."
                                );
                                return;
                            }
                        }

                        selected[rr][cc] = !selected[rr][cc];

                        button.setBackground(
                            selected[rr][cc] ? Ui.LAVENDER : Color.WHITE
                        );

                        button.setBorder(
                            BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                    selected[rr][cc]
                                        ? Ui.BERRY : Ui.BORDER,
                                    selected[rr][cc] ? 2 : 1
                                ),
                                new EmptyBorder(9, 5, 9, 5)
                            )
                        );

                        updateStatus.run();
                    });
                }

                grid.add(button);
            }
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Ui.CREAM);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        center.add(scroll, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(8, 12));
        footer.setOpaque(false);
        footer.add(status, BorderLayout.NORTH);

        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 9, 0)
        );
        actions.setOpaque(false);
        actions.add(collectButton);
        actions.add(closeButton);

        footer.add(actions, BorderLayout.SOUTH);
        root.add(footer, BorderLayout.SOUTH);

        /**
         * Collects all selected candies from the factory,
         * updates the production grid, resets the selections,
         * and displays the collection results and remaining
         * inventory capacity.
         */
        collectButton.addActionListener(e -> {
            ArrayList<int[]> positions = new ArrayList<>();

            for (int r = 0; r < rows; r++) {
                for (int col = 0; col < columns; col++) {
                    if (selected[r][col]) {
                        positions.add(new int[]{r, col});
                    }
                }
            }

            int[][] selectedPositions =
                positions.toArray(new int[0][]);

            int collected =
                c.getFactoryController().handleMultipleCandyPickup(
                    factory, selectedPositions
                );

            Candy[][] updatedGrid =
                c.getFactoryController().getProductionGrid(factory);

            for (int r = 0; r < rows; r++) {
                for (int col = 0; col < columns; col++) {
                    selected[r][col] = false;

                    Candy updated = updatedGrid[r][col];
                    JButton button = candyButtons[r][col];

                    button.removeAll();

                    if (updated == null) {
                        button.setText("EMPTY");
                        button.setFont(Ui.SMALL);
                        button.setForeground(Ui.MUTED);
                        button.setBackground(new Color(242, 237, 241));
                        button.setEnabled(false);

                    } else {
                        JLabel icon = new JLabel("🍬", SwingConstants.CENTER);
                        icon.setFont(new Font(
                            "Segoe UI Emoji", Font.PLAIN, 25
                        ));

                        JLabel type = new JLabel(
                            updated.getCandyType(), SwingConstants.CENTER
                        );
                        type.setFont(new Font(
                            "Segoe UI", Font.BOLD, 12
                        ));

                        JLabel flavor = new JLabel(
                            updated.getCandyFlavor(), SwingConstants.CENTER
                        );
                        flavor.setFont(Ui.SMALL);
                        flavor.setForeground(Ui.MUTED);

                        JPanel details = new JPanel();
                        details.setOpaque(false);
                        details.setLayout(new BoxLayout(
                            details, BoxLayout.Y_AXIS
                        ));

                        details.add(icon);
                        details.add(type);
                        details.add(flavor);

                        button.setText(null);
                        button.add(details, BorderLayout.CENTER);
                        button.setEnabled(true);
                        button.setBackground(Color.WHITE);
                    }

                    button.setBorder(
                        BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Ui.BORDER),
                            new EmptyBorder(9, 5, 9, 5)
                        )
                    );
                }
            }

            int remainingSlots =
                c.getInventoryController().getCapacity()
                - c.getInventoryController().getCandyCount();

            status.setText(
                collected + " candy item(s) collected. "
                + remainingSlots + " slot(s) remaining."
            );

            updateStatus.run();
            grid.revalidate();
            grid.repaint();

            Ui.message(
                dialog,
                collected > 0
                    ? collected + " candy item(s) added to your inventory!"
                    : "No candies were collected. Check your inventory capacity."
            );
        });

        closeButton.addActionListener(e -> dialog.dispose());

        updateStatus.run();

        dialog.setContentPane(root);
        dialog.setSize(850, 650);
        dialog.setMinimumSize(new Dimension(650, 500));
        dialog.setResizable(true);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
