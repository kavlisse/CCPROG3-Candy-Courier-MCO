
package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import controller.GameController;
import model.House;
import model.Candy;

/**
 * Displays the delivery quest dialog for a house in the Candy Courier game.
 * Shows the required candies, current collection progress,
 * and experience points awarded upon completing the delivery.
 *
 * @author Katelyn and Shaira
 * @version 3.0
 */
public class HousePanel {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private HousePanel() {}

    /**
     * Displays the delivery quest dialog for the specified house.
     * Shows the candy requirements and current collection progress.
     * Allows the player to deliver the required candies or cancel the quest.
     *
     * @param parent the parent component used for positioning dialogs
     * @param c the game controller used to access delivery functionality
     * @param house the house containing the delivery quest
     */
    public static void showDialog(
        Component parent,
        GameController c,
        House house
    ) {

        if (house.isDelivered()) {
            return;
        }

        boolean hasEnough =
            c.getHouseController().hasEnoughCandy(house);

        Candy[] candies = house.getRequiredCandies();
        int[] quantities = house.getRequiredQuantities();

        int[] collected =
            c.getHouseController().getOrderProgress(house);

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(parent),
            "Delivery Quest",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(Ui.CREAM);
        root.setBorder(new EmptyBorder(22, 24, 20, 24));

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(Ui.DARK);
        header.setBorder(new EmptyBorder(16, 18, 16, 18));
        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));

        JLabel eyebrow = Ui.eyebrow("CANDY DELIVERY REQUEST");
        eyebrow.setForeground(Ui.PINK);
        eyebrow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel(house.getName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "A resident needs your help!"
        );
        subtitle.setFont(Ui.SMALL);
        subtitle.setForeground(new Color(216, 198, 220));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(eyebrow);
        header.add(Box.createVerticalStrut(5));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        root.add(header, BorderLayout.NORTH);

        // CONTENT
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(
            content, BoxLayout.Y_AXIS
        ));

        JLabel requirementsTitle =
            Ui.eyebrow("ORDER REQUIREMENTS");

        requirementsTitle.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        content.add(requirementsTitle);
        content.add(Box.createVerticalStrut(14));

        // Candy requirements
        JPanel requirements = new JPanel(
            new GridLayout(0, 2, 10, 10)
        );
        requirements.setOpaque(false);

        for (int i = 0; i < candies.length; i++) {

            JPanel item = new JPanel();
            item.setBackground(Ui.BLUSH);
            item.setBorder(new EmptyBorder(12, 10, 12, 10));
            item.setLayout(new BoxLayout(
                item, BoxLayout.Y_AXIS
            ));

            JLabel candy = Ui.label(
                candies[i].getCandyType()
            );
            candy.setFont(new Font(
                "Segoe UI", Font.BOLD, 13
            ));
            candy.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel flavor = Ui.smallLabel(
                candies[i].getCandyFlavor()
            );
            flavor.setAlignmentX(Component.CENTER_ALIGNMENT);

            int currentCount =
                collected.length > i ? collected[i] : 0;

            JLabel quantity = new JLabel(
                currentCount + " / " + quantities[i]
            );
            quantity.setFont(new Font(
                "Segoe UI", Font.BOLD, 16
            ));
            quantity.setForeground(
                currentCount >= quantities[i]
                    ? new Color(55, 145, 100)
                    : Ui.BERRY
            );
            quantity.setAlignmentX(Component.CENTER_ALIGNMENT);

            item.add(candy);
            item.add(Box.createVerticalStrut(3));
            item.add(flavor);
            item.add(Box.createVerticalStrut(7));
            item.add(quantity);

            requirements.add(item);
        }

        int rows = (int) Math.ceil(candies.length / 2.0);
        int gridHeight = rows * 86 + Math.max(0, rows - 1) * 10;

        requirements.setPreferredSize(
            new Dimension(460, gridHeight)
        );
        requirements.setMaximumSize(
            new Dimension(900, gridHeight)
        );

        content.add(requirements);
        content.add(Box.createVerticalStrut(14));

        // DELIVERY STATUS
        JLabel deliveryStatus = new JLabel(
            hasEnough
                ? "You have all the required candies!"
                : "Not enough candies to deliver this order yet."
        );

        deliveryStatus.setFont(new Font(
            "Segoe UI", Font.BOLD, 12
        ));

        deliveryStatus.setForeground(
            hasEnough
                ? new Color(55, 145, 100)
                : Ui.BERRY
        );

        deliveryStatus.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        content.add(deliveryStatus);

        // XP REWARD
        if (hasEnough) {

            content.add(Box.createVerticalStrut(12));

            JLabel reward = new JLabel(
                "QUEST REWARD   +" + house.getXPReward() + " XP"
            );

            reward.setFont(new Font(
                "Segoe UI", Font.BOLD, 14
            ));
            reward.setForeground(Ui.BERRY);
            reward.setAlignmentX(
                Component.CENTER_ALIGNMENT
            );

            content.add(reward);
        }

        root.add(content, BorderLayout.CENTER);

        // BUTTONS
        JPanel footer = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 0)
        );
        footer.setOpaque(false);

        JButton cancel = Ui.secondaryButton("CANCEL");

        if (hasEnough) {

            JButton deliver = Ui.button("DELIVER ORDER");

            deliver.addActionListener(e -> {

                boolean confirm = Ui.confirm(
                    dialog,
                    "DELIVERY CONFIRMATION",
                    "Are you sure you want to deliver "
                        + house.getName() + "'s order?",
                    "DELIVER ORDER",
                    "CANCEL"
                );

                if (!confirm) {
                    return;
                }


                if (c.deliverHouseOrder(house)) {
                    dialog.dispose();

                    Ui.message(
                        parent,
                        "Quest completed! +" +
                        house.getXPReward() + " XP"
                    );
                } else {
                    Ui.message(
                        dialog,
                        "Not enough candy to complete this delivery."
                    );
                }
            });

            footer.add(deliver);
        }

        cancel.addActionListener(e -> dialog.dispose());

        footer.add(cancel);

        root.add(footer, BorderLayout.SOUTH);

        // DIALOG DIMENSIONS
        dialog.setContentPane(root);

        int dialogHeight = 290 + gridHeight;

        Dimension screenSize =
            Toolkit.getDefaultToolkit().getScreenSize();

        dialog.setSize(
            520,
            Math.min(dialogHeight, screenSize.height - 100)
        );

        dialog.setMinimumSize(new Dimension(480, 350));
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
