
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
     * Displays the factory's complete production grid without scrolling.
     *
     * @param parent the parent component used for positioning the dialog
     * @param c the game controller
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

        Dimension screenSize =
            Toolkit.getDefaultToolkit().getScreenSize();

        // Determine dialog dimensions based on the available screen size.
        int dialogWidth = Math.min(1100, screenSize.width - 60);
        int dialogHeight = Math.min(800, screenSize.height - 80);

        // Calculate the available space inside the dialog.
        int availableGridWidth = dialogWidth - 80;
        int availableGridHeight = dialogHeight - 240;

        // Calculate candy card dimensions based on the available space.
        int cellWidth = Math.min(
            140,
            Math.max(
                88,
                (availableGridWidth - (columns - 1) * 8) / columns
            )
        );

        int cellHeight = Math.min(
            92,
            Math.max(
                40,
                (availableGridHeight - (rows - 1) * 8) / rows
            )
        );

        // Calculate the complete grid dimensions.
        int gridWidth =
            columns * cellWidth + (columns - 1) * 8;

        int gridHeight =
            rows * cellHeight + (rows - 1) * 8;

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(parent),
            factory.getName(),
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(Ui.CREAM);
        root.setBorder(new EmptyBorder(22, 24, 20, 24));

        // HEADER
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
        heading.setLayout(new BoxLayout(
            heading, BoxLayout.Y_AXIS
        ));

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        root.add(heading, BorderLayout.NORTH);

        // CENTER CONTENT
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);

        JLabel inventoryStatus = new JLabel();
        inventoryStatus.setFont(Ui.SMALL);
        inventoryStatus.setForeground(Ui.DARK);

        JLabel status = new JLabel(" ");
        status.setFont(Ui.SMALL);
        status.setForeground(Ui.MUTED);

        JButton collectButton = new JButton("COLLECT SELECTED");
        collectButton.setFont(Ui.SMALL);
        collectButton.setBackground(Color.WHITE);
        collectButton.setForeground(Ui.DARK);
        collectButton.setFocusPainted(false);
        collectButton.setCursor(Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        ));
        collectButton.setBorder(new EmptyBorder(10, 16, 10, 16));

        JButton closeButton = Ui.secondaryButton("CLOSE");

        boolean[][] selected = new boolean[rows][columns];
        JButton[][] candyButtons = new JButton[rows][columns];

        // CANDY GRID
        JPanel grid = new JPanel(
            new GridLayout(rows, columns, 8, 8)
        );
        grid.setBackground(Ui.CREAM);
        grid.setPreferredSize(
            new Dimension(gridWidth, gridHeight)
        );

        /**
         * Updates the inventory count and selected candy count.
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

            collectButton.setEnabled(true);
            collectButton.setBackground(Color.WHITE);
            collectButton.setForeground(Ui.DARK);
        };

        center.add(inventoryStatus, BorderLayout.NORTH);

        // CREATE CANDY BUTTONS
        for (int r = 0; r < rows; r++) {
            for (int col = 0; col < columns; col++) {

                final int rr = r;
                final int cc = col;

                Candy candy = candies[r][col];

                JButton button = new JButton();
                button.setLayout(new BorderLayout(0, 0));
                button.setBackground(Color.WHITE);
                button.setOpaque(true);
                button.setFocusPainted(false);
                button.setCursor(Cursor.getPredefinedCursor(
                    Cursor.HAND_CURSOR
                ));

                button.setPreferredSize(
                    new Dimension(cellWidth, cellHeight)
                );

                button.setBorder(
                    BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Ui.BORDER),
                        new EmptyBorder(2, 4, 2, 4)
                    )
                );

                candyButtons[r][col] = button;

                if (candy == null) {
                    button.setText("EMPTY");
                    button.setFont(Ui.SMALL);
                    button.setForeground(Ui.MUTED);
                    button.setBackground(new Color(242, 237, 241));
                    button.setEnabled(false);

                } else {
                    button.add(
                        createCandyDetails(candy),
                        BorderLayout.CENTER
                    );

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
                            selected[rr][cc]
                                ? Ui.LAVENDER
                                : Color.WHITE
                        );

                        button.setBorder(
                            BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                    selected[rr][cc]
                                        ? Ui.BERRY
                                        : Ui.BORDER,
                                    selected[rr][cc] ? 2 : 1
                                ),
                                new EmptyBorder(6, 4, 6, 4)
                            )
                        );

                        updateStatus.run();
                    });
                }

                grid.add(button);
            }
        }

        // GRID CONTAINER
        JPanel gridContainer = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 0, 0)
        );
        gridContainer.setOpaque(false);
        gridContainer.add(grid);

        // Make the factory grid scrollable.
        JScrollPane scrollPane = new JScrollPane(gridContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(Ui.CREAM);
        scrollPane.getViewport().setBackground(Ui.CREAM);
        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scrollPane.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);

        center.add(scrollPane, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        // FOOTER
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

        // COLLECT SELECTED CANDIES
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

            if (positions.isEmpty()) {
                status.setText(
                    "Select at least one candy to collect."
                );
                return;
            }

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
                    button.setText(null);
                    button.setEnabled(true);
                    button.setBackground(Color.WHITE);

                    if (updated == null) {
                        button.setText("EMPTY");
                        button.setFont(Ui.SMALL);
                        button.setForeground(Ui.MUTED);
                        button.setBackground(
                            new Color(242, 237, 241)
                        );
                        button.setEnabled(false);

                    } else {
                        // Use the UPDATED candy, not the original candy.
                        button.add(
                            createCandyDetails(updated),
                            BorderLayout.CENTER
                        );
                    }

                    button.setBorder(
                        BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Ui.BORDER),
                            new EmptyBorder(6, 4, 6, 4)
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
        dialog.setSize(dialogWidth, dialogHeight);
        dialog.setMinimumSize(new Dimension(dialogWidth, dialogHeight));
        dialog.setMaximumSize(new Dimension(dialogWidth, dialogHeight));
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    /**
     * Creates a consistently styled panel displaying a candy's
     * icon, type, and flavor.
     *
     * @param candy the candy whose details will be displayed
     * @return a panel containing the candy's information
     */
    private static JPanel createCandyDetails(Candy candy) {

        JLabel icon = new JLabel(
            "🍬", SwingConstants.CENTER
        );
        icon.setFont(new Font(
            "Segoe UI Emoji", Font.PLAIN, 17
        ));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel type = new JLabel(
            candy.getCandyType(), SwingConstants.CENTER
        );
        type.setFont(new Font(
            "Segoe UI", Font.BOLD, 10
        ));
        type.setForeground(Ui.DARK);
        type.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel flavor = new JLabel(
            candy.getCandyFlavor(), SwingConstants.CENTER
        );
        flavor.setFont(new Font(
            "Segoe UI", Font.PLAIN, 9
        ));
        flavor.setForeground(Ui.MUTED);
        flavor.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(
            details, BoxLayout.Y_AXIS
        ));

        details.add(icon);
        details.add(type);
        details.add(flavor);

        return details;
    }
}
