
package view;

import java.awt.*;
import javax.swing.*;

/**
 * Allows players to enable or disable optional application features.
 * Core Candy Courier rules remain unchanged when optional features are off.
 * @author Katelyn and Shaira
 * @version 3.0 
*/
public class SettingsPanel extends JPanel {

    /** The main application frame used to access settings and navigate between screens. */
    private final MainFrame frame;

    /** Checkbox controlling whether factory and house data are loaded from Appendix text files. */
    private final JCheckBox appendixFileIO;

    /** Checkbox controlling whether the Save and Continue feature is enabled. */
    private final JCheckBox saveContinue;

    /**
     * Constructs the settings screen.
     * Initializes the optional feature checkboxes, descriptions, and action buttons.
     * Loads the current settings from the main application frame.
     *
     * @param frame the main application frame
     */
    public SettingsPanel(MainFrame frame) {
        this.frame = frame;

        setLayout(new GridBagLayout());
        setBackground(Ui.BACKGROUND);

        JPanel card = Ui.darkCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(650, 520));
        card.setBorder(BorderFactory.createEmptyBorder(34, 40, 34, 40));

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
            "Applies to new adventures. When off, new games use built-in base definitions."
        );
        styleDescription(appendixDescription);

        saveContinue = new JCheckBox("Enable Save and Continue");
        styleCheckBox(saveContinue);
        saveContinue.setSelected(
            frame.getSettings().isSaveContinueEnabled()
        );

        JLabel saveDescription = new JLabel(
            "When off, Save and Continue controls are hidden and active progress is not saved on exit."
        );
        styleDescription(saveDescription);

        JButton viewAppendixE = Ui.secondaryButton(
            "VIEW APPENDIX E VISUAL NOTES"
        );
        JButton save = Ui.button("SAVE SETTINGS");
        JButton cancel = Ui.darkButton("BACK TO MENU");

        for (JButton button : new JButton[]{
            viewAppendixE, save, cancel
        }) {
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setMaximumSize(new Dimension(360, 42));
            button.setPreferredSize(new Dimension(360, 42));
        }

        card.add(eyebrow);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(32));

        card.add(appendixFileIO);
        card.add(Box.createVerticalStrut(4));
        card.add(appendixDescription);
        card.add(Box.createVerticalStrut(22));

        card.add(saveContinue);
        card.add(Box.createVerticalStrut(4));
        card.add(saveDescription);
        card.add(Box.createVerticalStrut(35));

        card.add(viewAppendixE);
        card.add(Box.createVerticalStrut(18));
        card.add(save);
        card.add(Box.createVerticalStrut(10));
        card.add(cancel);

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
     * Applies consistent styling to a setting checkbox.
     * Configures its background transparency, text appearance,
     * alignment, and focus behavior.
     *
     * @param checkBox the checkbox whose appearance will be configured
     */
    private void styleCheckBox(JCheckBox checkBox) {
        checkBox.setOpaque(false);
        checkBox.setForeground(Color.WHITE);
        checkBox.setFont(new Font("Segoe UI", Font.BOLD, 14));
        checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        checkBox.setFocusPainted(false);
    }

    /**
     * Applies consistent styling to a setting description.
     * Configures the label's text color, font, and alignment.
     *
     * @param label the label whose appearance will be configured
     */
    private void styleDescription(JLabel label) {
        label.setForeground(new Color(190, 177, 198));
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }
}
