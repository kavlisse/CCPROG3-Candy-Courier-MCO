
package view;

import java.awt.*;
import javax.swing.*;

/**
 * Displays the settings screen for configuring optional features
 * in the Candy Courier game.
 * Allows players to enable or disable loading Factory and House data
 * from Appendix text files and the Save and Continue feature.
 *
 * @author Katelyn and Shaira
 * @version 3.0
 */
public class SettingsPanel extends JPanel {

    /** Checkbox controlling whether Factory and House data are loaded from Appendix text files. */
    private final JCheckBox appendixFileIO;

    /** Checkbox controlling whether the Save and Continue feature is enabled. */
    private final JCheckBox saveContinue;

    /**
     * Constructs the settings panel and initializes its components.
     * Loads the current optional feature settings, applies the
     * corresponding checkbox states, and creates the action buttons.
     *
     * @param frame the main application frame used for navigation
     *              and updating game settings
     */
    public SettingsPanel(MainFrame frame) {

        setLayout(new GridBagLayout());
        setBackground(Ui.BACKGROUND);

        JPanel card = Ui.darkCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(680, 540));
        card.setBorder(BorderFactory.createEmptyBorder(34, 48, 34, 48));

        JLabel eyebrow = Ui.eyebrow("OPTIONAL FEATURES");
        eyebrow.setForeground(Ui.PINK);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("SETTINGS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        appendixFileIO = new JCheckBox(
            "Load Factory and House Data from Appendix Text Files"
        );
        styleCheckBox(appendixFileIO);
        appendixFileIO.setSelected(
            frame.getSettings().isAppendixFileIOEnabled()
        );

        JLabel appendixDescription = new JLabel(
            "Applies to new adventures. When disabled, new games use built-in base definitions."
        );
        styleDescription(appendixDescription);

        saveContinue = new JCheckBox("Enable Save and Continue");
        styleCheckBox(saveContinue);
        saveContinue.setSelected(
            frame.getSettings().isSaveContinueEnabled()
        );

        JLabel saveDescription = new JLabel(
            "When disabled, Save and Continue controls are hidden and active progress is not saved on exit."
        );
        styleDescription(saveDescription);

        // ACTION BUTTONS
        JButton viewAppendixE = Ui.secondaryButton(
            "VIEW APPENDIX E VISUAL NOTES"
        );
        JButton save = Ui.button("SAVE SETTINGS");
        JButton cancel = Ui.darkButton("BACK TO MENU");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(
            buttonPanel, BoxLayout.Y_AXIS
        ));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 160)
        );

        for (JButton button : new JButton[]{
            viewAppendixE, save, cancel
        }) {
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setMaximumSize(new Dimension(360, 44));
            button.setPreferredSize(new Dimension(360, 44));
        }

        buttonPanel.add(viewAppendixE);
        buttonPanel.add(Box.createVerticalStrut(16));
        buttonPanel.add(save);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(cancel);

        // LEFT-ALIGNED CONTENT
        card.add(eyebrow);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(38));

        card.add(appendixFileIO);
        card.add(Box.createVerticalStrut(7));
        card.add(appendixDescription);
        card.add(Box.createVerticalStrut(28));

        card.add(saveContinue);
        card.add(Box.createVerticalStrut(7));
        card.add(saveDescription);
        card.add(Box.createVerticalStrut(42));

        // CENTERED BUTTONS
        card.add(buttonPanel);

        // ACTION LISTENERS
        viewAppendixE.addActionListener(
            e -> frame.showAppendixEVisualNotes()
        );

        save.addActionListener(e -> {
            frame.updateSettings(
                appendixFileIO.isSelected(),
                saveContinue.isSelected()
            );
            frame.showMenu();
        });

        cancel.addActionListener(e -> frame.showMenu());

        add(card);
    }

    /**
     * Applies the visual styling and interaction settings
     * to an optional feature checkbox.
     * Uses a custom pink toggle icon instead of the default
     * operating-system checkbox appearance.
     *
     * @param checkBox the checkbox whose appearance will be configured
     */
    private void styleCheckBox(JCheckBox checkBox) {
        checkBox.setOpaque(false);
        checkBox.setForeground(Color.WHITE);
        checkBox.setFont(new Font("Segoe UI", Font.BOLD, 14));
        checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        checkBox.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 28)
        );
        checkBox.setFocusPainted(false);
        checkBox.setBorderPainted(false);
        checkBox.setIconTextGap(12);
        checkBox.setCursor(Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        ));

        checkBox.setIcon(new ToggleIcon());
        checkBox.setSelectedIcon(new ToggleIcon());
    }

    /**
     * Applies consistent styling to a settings description label.
     * Configures the text color, font, and left alignment.
     *
     * @param label the description label whose appearance will be configured
     */
    private void styleDescription(JLabel label) {
        label.setForeground(new Color(190, 177, 198));
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 22)
        );
    }

    /**
     * Draws the custom pink toggle switch used by the settings checkboxes.
     * Displays a pink track and a white circular knob whose position
     * changes according to the checkbox selection state.
     */
    private static class ToggleIcon implements Icon {

        /**
         * Returns the width of the toggle switch.
         *
         * @return the toggle width
         */
        @Override
        public int getIconWidth() {
            return 46;
        }

        /**
         * Returns the height of the toggle switch.
         *
         * @return the toggle height
         */
        @Override
        public int getIconHeight() {
            return 24;
        }

        /**
         * Paints the toggle track and its circular knob.
         *
         * @param component the component displaying the icon
         * @param graphics the graphics context used for drawing
         * @param x the horizontal drawing position
         * @param y the vertical drawing position
         */
        @Override
        public void paintIcon(
            Component component,
            Graphics graphics,
            int x,
            int y
        ) {
            JCheckBox checkBox = (JCheckBox) component;
            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(checkBox.isSelected()
                ? Ui.PINK
                : new Color(105, 88, 112)
            );

            g2.fillRoundRect(
                x, y + 2, 46, 20, 20, 20
            );

            int knobX = checkBox.isSelected()
                ? x + 25
                : x + 3;

            g2.setColor(Color.WHITE);
            g2.fillOval(
                knobX, y + 4, 16, 16
            );

            g2.dispose();
        }
    }
}
