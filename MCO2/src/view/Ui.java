
package view;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Provides reusable UI components, styles, colors, fonts,
 * and dialog utilities used throughout the game.
 *
 * @author Katelyn and Shaira
 * @version 1.0
 */
final class Ui {

    // ==========================================
    // COLOR PALETTE
    // ==========================================

    /** Main background color of the application. */
    static final Color BACKGROUND = new Color(29, 21, 38);

    /** Default surface color for panels and containers. */
    static final Color SURFACE = new Color(48, 35, 57);

    /** Lighter surface color used for buttons and accents. */
    static final Color SURFACE_LIGHT = new Color(62, 46, 72);

    /** Dark color used for headings and text. */
    static final Color DARK = new Color(42, 27, 51);

    /** Primary berry accent color. */
    static final Color BERRY = new Color(190, 91, 143);

    /** Pink accent color. */
    static final Color PINK = new Color(239, 177, 204);

    /** Light blush background color. */
    static final Color BLUSH = new Color(255, 237, 244);

    /** Main cream background color for pages. */
    static final Color CREAM = new Color(250, 246, 248);

    /** Lavender accent color. */
    static final Color LAVENDER = new Color(218, 207, 242);

    /** Green accent color. */
    static final Color GREEN = new Color(119, 176, 111);

    /** Darker green color used for buttons. */
    static final Color GREEN_DARK = new Color(73, 132, 79);

    /** Gold accent color. */
    static final Color GOLD = new Color(246, 205, 112);

    /** Default text color. */
    static final Color INK = new Color(65, 48, 67);

    /** Muted color for secondary text. */
    static final Color MUTED = new Color(151, 133, 153);

    /** Border color used for input fields and components. */
    static final Color BORDER = new Color(232, 218, 230);

    /** Standard white color. */
    static final Color WHITE = Color.WHITE;


    // ==========================================
    // FONT STYLES
    // ==========================================

    /** Large font used for main titles. */
    static final Font TITLE =
        new Font("Segoe UI", Font.BOLD, 32);

    /** Font used for section headings. */
    static final Font HEADING =
        new Font("Segoe UI", Font.BOLD, 23);

    /** Font used for smaller headings. */
    static final Font SUBHEADING =
        new Font("Segoe UI", Font.BOLD, 16);

    /** Standard font used for body text. */
    static final Font BODY =
        new Font("Segoe UI", Font.PLAIN, 14);

    /** Font used for buttons. */
    static final Font BUTTON =
        new Font("Segoe UI", Font.BOLD, 13);

    /** Small font used for secondary information. */
    static final Font SMALL =
        new Font("Segoe UI", Font.PLAIN, 12);


    /**
     * Private constructor prevents the creation of Ui objects.
     * All components and styling methods are static utilities.
     */
    private Ui() {}


    // ==========================================
    // PANEL COMPONENTS
    // ==========================================

    /**
     * Creates a standard page panel with a BorderLayout,
     * cream background, and consistent padding.
     *
     * @return the configured page panel
     */
    static JPanel page() {
        JPanel p = new JPanel(new BorderLayout(18, 18));
        p.setBackground(CREAM);
        p.setBorder(new EmptyBorder(26, 28, 26, 28));
        return p;
    }

    /**
     * Creates a label styled as a section heading.
     *
     * @param text the heading text
     * @return the styled heading label
     */
    static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(HEADING);
        l.setForeground(DARK);
        return l;
    }

    /**
     * Creates a standard body text label.
     *
     * @param text the label text
     * @return the styled label
     */
    static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BODY);
        l.setForeground(INK);
        return l;
    }

    /**
     * Creates a small label for secondary information.
     *
     * @param text the label text
     * @return the styled small label
     */
    static JLabel smallLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SMALL);
        l.setForeground(MUTED);
        return l;
    }

    /**
     * Creates a small accent-colored label for category
     * names and introductory text.
     *
     * @param text the label text
     * @return the styled eyebrow label
     */
    static JLabel eyebrow(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(BERRY);
        return l;
    }

    /**
     * Creates a white rounded panel with a shadow effect.
     *
     * @return the rounded card panel
     */
    static JPanel card() {
        return new RoundedPanel(WHITE, 18);
    }

    /**
     * Creates a dark rounded panel.
     *
     * @return the dark rounded card panel
     */
    static JPanel darkCard() {
        return new RoundedPanel(SURFACE, 18);
    }

    /**
     * Creates a blush-colored rounded panel.
     *
     * @return the accent-colored card panel
     */
    static JPanel accentCard() {
        return new RoundedPanel(BLUSH, 18);
    }

    /**
     * Creates a transparent panel with a vertical BoxLayout.
     *
     * @return the configured section panel
     */
    static JPanel section() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }


    // ==========================================
    // BUTTON COMPONENTS
    // ==========================================

    /**
     * Creates a primary berry-colored button.
     *
     * @param text the button text
     * @return the styled button
     */
    static JButton button(String text) {
        return new GameButton(text, BERRY, WHITE);
    }

    /**
     * Creates a secondary blush-colored button.
     *
     * @param text the button text
     * @return the styled button
     */
    static JButton secondaryButton(String text) {
        return new GameButton(text, BLUSH, DARK);
    }

    /**
     * Creates a dark-colored button.
     *
     * @param text the button text
     * @return the styled button
     */
    static JButton darkButton(String text) {
        return new GameButton(text, SURFACE_LIGHT, WHITE);
    }

    /**
     * Creates a green-colored button.
     *
     * @param text the button text
     * @return the styled button
     */
    static JButton greenButton(String text) {
        return new GameButton(text, GREEN_DARK, WHITE);
    }


    // ==========================================
    // INPUT COMPONENTS
    // ==========================================

    /**
     * Applies consistent styling to a text field,
     * including its font, colors, caret, selection,
     * and border.
     *
     * @param field the text field to style
     */
    static void styleTextField(JTextField field) {
        field.setFont(BODY);
        field.setForeground(DARK);
        field.setBackground(WHITE);
        field.setCaretColor(BERRY);
        field.setSelectionColor(PINK);
        field.setSelectedTextColor(DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(12, 14, 12, 14)
        ));
    }


    // ==========================================
    // PROGRESS BAR
    // ==========================================

    /**
     * Creates a styled progress bar with a bounded value.
     *
     * @param value the current progress value
     * @param max the maximum progress value
     * @return the configured progress bar
     */
    static JProgressBar progressBar(int value, int max) {
        JProgressBar bar = new JProgressBar(0, Math.max(1, max));
        bar.setValue(Math.max(0, Math.min(value, max)));
        bar.setStringPainted(false);
        bar.setBorderPainted(false);
        bar.setBackground(new Color(235, 226, 236));
        bar.setForeground(BERRY);
        bar.setPreferredSize(new Dimension(180, 9));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 9));
        return bar;
    }


    // ==========================================
    // CUSTOM DIALOGS
    // ==========================================

    /**
     * Displays an informational dialog with a default
     * confirmation button.
     *
     * @param parent the parent component
     * @param message the message to display
     */
    static void message(Component parent, String message) {
        showDialog(
            parent,
            "CANDY COURIER",
            message,
            "GOT IT",
            null,
            null
        );
    }

 


    /**
     * Displays a styled confirmation dialog using the game's
     * cream background, dark header, and matching action buttons.
     *
     * @param parent the parent component used for positioning the dialog
     * @param title the title displayed in the dialog
     * @param message the confirmation message
     * @param yesText the label of the confirmation button
     * @param noText the label of the cancellation button
     * @return true if the player confirms; false otherwise
     */
    static boolean confirm(
        Component parent,
        String title,
        String message,
        String yesText,
        String noText
    ) {

        final boolean[] result = {false};

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(parent),
            title,
            Dialog.ModalityType.APPLICATION_MODAL
        );

        // MAIN CONTAINER
        JPanel root = new JPanel(new BorderLayout(0, 22));
        root.setBackground(CREAM);
        root.setBorder(new EmptyBorder(24, 26, 24, 26));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK);
        header.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel heading = new JLabel(title);
        heading.setFont(HEADING);
        heading.setForeground(WHITE);
        heading.setHorizontalAlignment(SwingConstants.CENTER);

        header.add(heading, BorderLayout.CENTER);

        // MESSAGE - OUTSIDE THE DARK HEADER
        JLabel description = new JLabel(
            "<html><div style='width:420px; text-align:center;'>"
            + message.replace("\n", "<br>")
            + "</div></html>"
        );
        description.setFont(SMALL);
        description.setForeground(INK);
        description.setHorizontalAlignment(SwingConstants.CENTER);

        // BUTTONS
        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 0)
        );
        actions.setOpaque(false);

        JButton accept = button(yesText);
        JButton cancel = secondaryButton(noText);

        accept.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });

        cancel.addActionListener(e -> dialog.dispose());

        actions.add(accept);
        actions.add(cancel);

        // ASSEMBLE
        root.add(header, BorderLayout.NORTH);
        root.add(description, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        dialog.setSize(520, 240);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return result[0];
    }




    /**
     * Displays a styled exit confirmation dialog with multiple options.
     * Uses the game's standard colors, centered typography,
     * and matching action buttons.
     *
     * @param parent the parent component used for positioning the dialog
     * @param eyebrow the small heading displayed above the title
     * @param title the main title displayed in the dialog
     * @param message the supporting message displayed below the title
     * @param options the labels displayed on the action buttons
     * @return the index of the selected option, or -1 if closed
     */
    static int styledExitConfirm(
        Component parent,
        String eyebrow,
        String title,
        String message,
        String... options
    ) {

        final int[] result = {-1};

        Window owner = SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(
            owner,
            "EXIT CANDY COURIER",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(CREAM);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(DARK);
        header.setBorder(new EmptyBorder(18, 20, 18, 20));
        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));

        JLabel eyebrowLabel = eyebrow(eyebrow);
        eyebrowLabel.setForeground(PINK);
        eyebrowLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(HEADING);
        titleLabel.setForeground(WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel messageLabel = new JLabel(
            "<html><div style='text-align:center;'>"
            + message
            + "</div></html>"
        );
        messageLabel.setFont(BODY);
        messageLabel.setForeground(INK);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(eyebrowLabel);
        header.add(Box.createVerticalStrut(6));
        header.add(titleLabel);

        root.add(header, BorderLayout.NORTH);

        // MESSAGE
        JPanel messagePanel = new JPanel(new GridBagLayout());
        messagePanel.setOpaque(false);
        messagePanel.add(messageLabel);

        root.add(messagePanel, BorderLayout.CENTER);

        // BUTTONS
        JPanel actions = new JPanel(
            new GridLayout(1, options.length, 10, 0)
        );
        actions.setOpaque(false);

        for (int i = 0; i < options.length; i++) {

            final int choice = i;

            JButton actionButton = (i == 0)
                ? button(options[i])
                : secondaryButton(options[i]);

            actionButton.addActionListener(e -> {
                result[0] = choice;
                dialog.dispose();
            });

            actions.add(actionButton);
        }

        root.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        dialog.setSize(
            options.length == 3 ? 650 : 480,
            235
        );
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return result[0];
    }


    /**
     * Displays a styled confirmation dialog using the game's
     * dark header, centered typography, and matching action buttons.
     *
     * @param parent the parent component used for positioning the dialog
     * @param eyebrow the small heading displayed above the title
     * @param title the main title displayed in the dialog
     * @param message the supporting message displayed below the title
     * @param yesText the label of the confirmation button
     * @param noText the label of the cancellation button
     * @return true if the player confirms; false otherwise
     */
    static boolean styledConfirm(
        Component parent,
        String eyebrow,
        String title,
        String message,
        String yesText,
        String noText
    ) {

        final boolean[] result = {false};

        Window owner = SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(
            owner,
            title,
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(CREAM);
        root.setBorder(new EmptyBorder(22, 26, 24, 26));

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(DARK);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));
        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));

        JLabel eyebrowLabel = eyebrow(eyebrow);
        eyebrowLabel.setForeground(PINK);
        eyebrowLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(HEADING);
        titleLabel.setForeground(WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(eyebrowLabel);
        header.add(Box.createVerticalStrut(7));
        header.add(titleLabel);

        // MESSAGE
        JTextArea messageLabel = new JTextArea(message);
        messageLabel.setFont(BODY);
        messageLabel.setForeground(DARK);
        messageLabel.setBackground(CREAM);
        messageLabel.setEditable(false);
        messageLabel.setFocusable(false);
        messageLabel.setLineWrap(true);
        messageLabel.setWrapStyleWord(true);
        messageLabel.setOpaque(false);
        messageLabel.setBorder(null);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(2, 0, 2, 0));
        content.add(messageLabel, BorderLayout.CENTER);

        // BUTTONS
        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 0)
        );
        actions.setOpaque(false);

        JButton accept = button(yesText);
        JButton cancel = secondaryButton(noText);

        accept.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });

        cancel.addActionListener(e -> dialog.dispose());

        actions.add(accept);
        actions.add(cancel);

        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(480, 210));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return result[0];
    }




    /**
     * Creates and displays a custom modal dialog with
     * a heading, message, and action buttons.
     *
     * @param parent the parent component
     * @param title the dialog title
     * @param message the message to display
     * @param yesText the accept button text
     * @param yesAction the action performed when accepted
     * @param noText the optional cancel button text
     */
    private static void showDialog(
        Component parent,
        String title,
        String message,
        String yesText,
        Runnable yesAction,
        String noText
    ) {
        // Get the window containing the parent component.
        Window owner = SwingUtilities.getWindowAncestor(parent);

        // Create an application-modal dialog.
        JDialog dialog = new JDialog(
            owner,
            title,
            Dialog.ModalityType.APPLICATION_MODAL
        );

        // Configure the main dialog container.
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(CREAM);
        root.setBorder(new EmptyBorder(22, 24, 20, 24));

        // Create and style the dialog heading.
        JLabel heading = new JLabel(title);
        heading.setFont(SUBHEADING);
        heading.setForeground(DARK);

        // Format the message to support line breaks and wrapping.
        JLabel body = new JLabel(
            "<html><div style='width:310px; line-height:1.5;'>"
            + message.replace("\n", "<br>")
            + "</div></html>"
        );
        body.setFont(BODY);
        body.setForeground(INK);

        // Add the heading and message to the dialog.
        root.add(heading, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);

        // Create the panel containing the dialog buttons.
        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        actions.setOpaque(false);

        // Add a cancel button only when a cancel label is provided.
        if (noText != null) {
            JButton cancel = secondaryButton(noText);
            cancel.addActionListener(e -> dialog.dispose());
            actions.add(cancel);
        }

        // Create the accept button and execute its action when clicked.
        JButton accept = button(yesText);
        accept.addActionListener(e -> {
            if (yesAction != null) yesAction.run();
            dialog.dispose();
        });
        actions.add(accept);

        // Add the buttons and configure the dialog window.
        root.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(380, 190));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }


    // ==========================================
    // CUSTOM ROUNDED PANEL
    // ==========================================

    /**
     * A JPanel subclass that draws a rounded background
     * with a subtle shadow effect.
     */
    static class RoundedPanel extends JPanel {

        /** Background color of the rounded panel. */
        private final Color fill;

        /** Corner radius of the rounded panel. */
        private final int radius;

        /**
         * Constructs a rounded panel with the specified
         * background color and corner radius.
         *
         * @param fill the panel background color
         * @param radius the corner radius
         */
        RoundedPanel(Color fill, int radius) {
            this.fill = fill;
            this.radius = radius;
            setOpaque(false);
            setBorder(new EmptyBorder(18, 20, 18, 20));
        }

        /**
         * Paints the rounded panel background and its shadow.
         *
         * @param g the Graphics object used for painting
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            // Enable anti-aliasing for smoother rounded edges.
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Draw a subtle shadow behind the panel.
            g2.setColor(new Color(30, 20, 35, 13));
            g2.fillRoundRect(
                1, 3, getWidth() - 2, getHeight() - 4,
                radius, radius
            );

            // Draw the panel's rounded background.
            g2.setColor(fill);
            g2.fillRoundRect(
                0, 0, getWidth() - 2, getHeight() - 5,
                radius, radius
            );

            // Release the copied graphics context.
            g2.dispose();

            super.paintComponent(g);
        }
    }


    // ==========================================
    // CUSTOM GAME BUTTON
    // ==========================================

    /**
     * A JButton subclass that provides custom rounded styling
     * and a hover effect.
     */
    static class GameButton extends JButton {

        /** Default background color of the button. */
        private final Color base;

        /** Text color of the button. */
        private final Color foreground;

        /** Tracks whether the mouse is hovering over the button. */
        private boolean hovered;

        /**
         * Constructs a custom game button with the specified
         * text, background color, and foreground color.
         *
         * @param text the button text
         * @param base the background color
         * @param foreground the text color
         */
        GameButton(String text, Color base, Color foreground) {
            super(text);
            this.base = base;
            this.foreground = foreground;

            // Configure the button's appearance and behavior.
            setFont(BUTTON);
            setForeground(foreground);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            ));
            setBorder(new EmptyBorder(12, 19, 12, 19));

            // Update the hover state when the mouse enters or exits.
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        /**
         * Paints the custom rounded button and changes its
         * background color when hovered or disabled.
         *
         * @param g the Graphics object used for painting
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            // Enable anti-aliasing for smoother button edges.
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Brighten the background when the button is hovered.
            Color fill = (isEnabled() && hovered)
                ? base.brighter()
                : base;

            // Draw the rounded button background.
            g2.setColor(fill);
            g2.fillRoundRect(
                0, 0, getWidth(), getHeight(), 13, 13
            );

            // Release the copied graphics context.
            g2.dispose();

            // Update the text color and cursor based on enabled state.
            setForeground(isEnabled() ? foreground : MUTED);
            setCursor(Cursor.getPredefinedCursor(
                isEnabled() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR
            ));

            super.paintComponent(g);
        }
    }
}
