
package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import controller.GameController;
import model.Candy;
import model.House;

/**
 * Displays the delivery orders available to the player.
 * Shows each house's delivery requirements, required player level,
 * candy collection progress, completion status, and experience reward.
 * @author Katelyn and Shaira
 * @version 3.0
 */
public class OrdersPanel extends JPanel {

    /** The game controller used to retrieve house and order information. */
    private final GameController c;

    /** The container that holds the individual delivery order cards. */
    private final JPanel ordersContainer = new JPanel();

    /**
     * Constructs the orders panel and initializes its layout and components.
     * Creates a scrollable area for displaying the available delivery orders
     * and loads the current orders.
     *
     * @param c the game controller used to access house and order data
     */
    public OrdersPanel(GameController c) {
        this.c = c;

        setLayout(new BorderLayout(18, 18));
        setBackground(Ui.CREAM);
        setBorder(new EmptyBorder(25, 28, 25, 28));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));

        header.add(Ui.eyebrow("QUEST BOARD"));
        header.add(Box.createVerticalStrut(5));
        header.add(Ui.heading("Delivery Orders"));
        header.add(Box.createVerticalStrut(5));

        JLabel subtitle = Ui.smallLabel(
            "Complete deliveries to earn experience points."
        );
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        ordersContainer.setLayout(new BoxLayout(
            ordersContainer, BoxLayout.Y_AXIS
        ));
        ordersContainer.setBackground(Ui.CREAM);

        JScrollPane scroll = new JScrollPane(ordersContainer);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Ui.CREAM);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    /**
     * Refreshes the delivery order list.
     * Removes the existing order cards and recreates them using
     * the latest house information retrieved from the game controller.
     */
    public void refresh() {
        ordersContainer.removeAll();

        for (House house : c.getHouseController().getHouses()) {
            ordersContainer.add(createOrderCard(house));
            ordersContainer.add(Box.createVerticalStrut(15));
        }

        ordersContainer.revalidate();
        ordersContainer.repaint();
    }

    /**
     * Creates a visual card containing the details of a specific delivery order.
     * Displays the house name, delivery status, required player level,
     * required candies and quantities, collected candy progress,
     * and experience points earned upon completion.
     *
     * @param house the house whose delivery order information will be displayed
     * @return a JPanel containing the formatted delivery order card
     */
    private JPanel createOrderCard(House house) {
        boolean delivered = house.isDelivered();

        JPanel card = Ui.card();
        card.setLayout(new BorderLayout(14, 14));
        card.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)
        );

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(
            titleGroup, BoxLayout.Y_AXIS
        ));

        JLabel name = Ui.heading(house.getName());

        JLabel location = Ui.smallLabel(
            "ROW " + (house.getRow() + 1)
            + "  •  COLUMN " + (house.getColumn() + 1)
        );

        JLabel description = Ui.smallLabel(
            "CANDY DELIVERY REQUEST"
        );

        titleGroup.add(name);
        titleGroup.add(Box.createVerticalStrut(5));
        titleGroup.add(location);
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(description);

        JLabel status = new JLabel(
            delivered ? "COMPLETED" : "PENDING"
        );

        status.setFont(new Font("Segoe UI", Font.BOLD, 10));
        status.setForeground(
            delivered ? Ui.GREEN_DARK : Ui.BERRY
        );
        status.setBorder(new EmptyBorder(8, 12, 8, 12));
        status.setOpaque(true);
        status.setBackground(
            delivered
                ? new Color(226, 242, 224)
                : Ui.BLUSH
        );

        header.add(titleGroup, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        // REQUIREMENTS
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(
            content, BoxLayout.Y_AXIS
        ));

        JPanel levelPanel = new JPanel(new BorderLayout());
        levelPanel.setBackground(Ui.BLUSH);
        levelPanel.setBorder(
            new EmptyBorder(9, 12, 9, 12)
        );

        JLabel levelLabel = Ui.smallLabel(
            "REQUIRED PLAYER LEVEL"
        );

        JLabel levelValue = Ui.label(
            house.getAccomplishableRank() + "-Star Rank"
        );
        levelValue.setFont(new Font(
            "Segoe UI", Font.BOLD, 13
        ));
        levelValue.setForeground(Ui.BERRY);

        levelPanel.add(levelLabel, BorderLayout.WEST);
        levelPanel.add(levelValue, BorderLayout.EAST);

        content.add(levelPanel);
        content.add(Box.createVerticalStrut(9));

        JPanel requirements = new JPanel(
            new GridLayout(0, 2, 9, 9)
        );
        requirements.setOpaque(false);

        Candy[] candies = house.getRequiredCandies();
        int[] quantities = house.getRequiredQuantities();

        int[] collected =
            c.getHouseController().getOrderProgress(house);

        for (int i = 0; i < candies.length; i++) {

            JPanel item = new JPanel(new BorderLayout(8, 0));
            item.setBackground(Ui.BLUSH);
            item.setBorder(
                new EmptyBorder(10, 12, 10, 12)
            );

            JLabel candy = Ui.label(
                candies[i].getCandyType()
                + " - "
                + candies[i].getCandyFlavor()
            );

            JLabel quantity = Ui.label(
                (collected.length > i ? collected[i] : 0)
                + " / " + quantities[i]
            );

            quantity.setFont(new Font(
                "Segoe UI", Font.BOLD, 13
            ));
            quantity.setForeground(Ui.BERRY);

            item.add(candy, BorderLayout.CENTER);
            item.add(quantity, BorderLayout.EAST);

            requirements.add(item);
        }

        content.add(requirements);
        card.add(content, BorderLayout.CENTER);

        // FOOTER
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JLabel reward = Ui.label(
            "+" + house.getXPReward() + " XP"
        );
        reward.setFont(new Font(
            "Segoe UI", Font.BOLD, 16
        ));
        reward.setForeground(Ui.BERRY);

        footer.add(reward, BorderLayout.WEST);

        if (delivered) {
            JLabel complete = Ui.smallLabel(
                "Delivery completed"
            );
            footer.add(complete, BorderLayout.EAST);
        } else {
            JLabel instruction = Ui.smallLabel(
                "Visit this house on the world map to deliver."
            );
            footer.add(instruction, BorderLayout.EAST);
        }

        card.add(footer, BorderLayout.SOUTH);

        return card;
    }
}
