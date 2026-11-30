
package view;

import java.awt.*;
import javax.swing.*;

/**
 * Displays the instructions and basic gameplay guide for Candy Courier.
 * Explains the movement controls, location interactions, delivery orders,
 * adventure management, and progress-saving features.
 *
 * @author Katelyn and Shaira
 * @version 1.1
 */
public class HowToPlayPanel extends JPanel {

    /** The main application frame used for navigation between screens. */
    private final MainFrame frame;

    /** Background color used for the instruction cards. */
    private static final Color CARD =
        new Color(48, 35, 57);

    /** Muted text color used for subtitles and descriptions. */
    private static final Color MUTED =
        new Color(205, 190, 210);

    /**
     * Constructs the How To Play panel and displays the game instructions.
     *
     * @param frame the main application frame used to start the adventure
     *              or return to the previous screen
     */
    public HowToPlayPanel(MainFrame frame) {

        this.frame = frame;

        setLayout(new GridBagLayout());
        setBackground(Ui.BACKGROUND);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(
            content, BoxLayout.Y_AXIS
        ));
        content.setBackground(Ui.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(
            25, 35, 25, 35
        ));

        JLabel eyebrow = Ui.eyebrow("CANDY COURIER GUIDE");
        eyebrow.setForeground(Ui.PINK);
        eyebrow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("HOW TO PLAY");
        title.setFont(new Font(
            "Segoe UI", Font.BOLD, 32
        ));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "Everything you need to start your adventure."
        );
        subtitle.setFont(Ui.BODY);
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(eyebrow);
        content.add(Box.createVerticalStrut(8));
        content.add(title);
        content.add(Box.createVerticalStrut(8));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(25));

        // INSTRUCTIONS

        content.add(createInstruction(
            "01",
            "MOVE AROUND",
            "Use W, A, S, D or the arrow keys to explore the world."
        ));

        content.add(Box.createVerticalStrut(10));

        content.add(createInstruction(
            "02",
            "INTERACT WITH LOCATIONS",
            "Move onto a house or factory, then press SPACE or ENTER "
                + "to interact with it."
        ));

        content.add(Box.createVerticalStrut(10));

        content.add(createInstruction(
            "03",
            "COMPLETE DELIVERY ORDERS",
            "Visit houses to check their orders, collect the required "
                + "candies, and complete deliveries."
        ));

        content.add(Box.createVerticalStrut(10));

        content.add(createInstruction(
            "04",
            "MANAGE YOUR ADVENTURE",
            "Check your inventory, orders, factories, and courier "
                + "profile using the sidebar."
        ));

        content.add(Box.createVerticalStrut(10));

        content.add(createInstruction(
            "05",
            "SAVE YOUR PROGRESS",
            "Click SAVE GAME to save your adventure and update "
                + "your leaderboard standing."
        ));

        content.add(Box.createVerticalStrut(25));

        JButton play = Ui.button("LET'S PLAY  →");
        play.setAlignmentX(Component.CENTER_ALIGNMENT);
        play.setMaximumSize(new Dimension(340, 46));
        play.setPreferredSize(new Dimension(340, 46));
        play.addActionListener(e ->
            frame.startAdventureAfterInstructions()
        );

        JButton back = Ui.darkButton("BACK");
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        back.setMaximumSize(new Dimension(340, 42));
        back.setPreferredSize(new Dimension(340, 42));
        back.addActionListener(e ->
            frame.backFromHowToPlay()
        );

        content.add(play);
        content.add(Box.createVerticalStrut(9));
        content.add(back);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll);
    }

    /**
     * Creates an instruction card containing a step number, heading,
     * and description.
     *
     * @param number the displayed instruction number
     * @param heading the title of the instruction
     * @param description the explanation of the gameplay instruction
     * @return a JPanel containing the formatted instruction card
     */
    private JPanel createInstruction(
        String number,
        String heading,
        String description
    ) {

        JPanel card = new JPanel(new BorderLayout(15, 5));
        card.setBackground(CARD);

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(75, 57, 84), 1
            ),
            BorderFactory.createEmptyBorder(
                13, 16, 13, 16
            )
        ));

        JLabel numberLabel = new JLabel(number);
        numberLabel.setFont(new Font(
            "Segoe UI", Font.BOLD, 19
        ));
        numberLabel.setForeground(Ui.PINK);
        numberLabel.setPreferredSize(new Dimension(35, 35));
        numberLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel title = new JLabel(heading);
        title.setFont(new Font(
            "Segoe UI", Font.BOLD, 13
        ));
        title.setForeground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(
            "<html><div style='width: 390px;'>"
                + description
                + "</div></html>"
        );

        descriptionLabel.setFont(Ui.SMALL);
        descriptionLabel.setForeground(MUTED);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(
            text, BoxLayout.Y_AXIS
        ));

        text.add(title);
        text.add(Box.createVerticalStrut(5));
        text.add(descriptionLabel);

        card.add(numberLabel, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);

        card.setMaximumSize(new Dimension(540, 95));
        card.setPreferredSize(new Dimension(540, 85));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        return card;
    }
}
