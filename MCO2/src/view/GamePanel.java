
package view;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import controller.GameController;
import model.*;

/**
 * Represents the main gameplay interface of the Candy Courier game.
 * Manages the game's content panels, player information, navigation,
 * keyboard controls, movement, and interactions with world locations.
 *
 * @author Katelyn and Shaira
 * @version 3.0
 */
public class GamePanel extends JPanel {

    /** The main application frame used for screen navigation and game management. */
    private final MainFrame frame;

    /** The game controller used to manage gameplay operations. */
    private final GameController controller;

    /** Manages the different content screens displayed in the game panel. */
    private final CardLayout contentCards = new CardLayout();

    /** Container that holds the different gameplay screens. */
    private final JPanel content = new JPanel(contentCards);

    /** Panel that displays the player's current information. */
    private final PlayerInfoPanel playerInfo =
        new PlayerInfoPanel();

    /** Panel that displays the game world and its locations. */
    private final WorldPanel worldPanel;

    /** Panel that displays the player's collected candies. */
    private final InventoryPanel inventoryPanel;

    /** Panel that displays the player's delivery orders. */
    private final OrdersPanel ordersPanel;

    /** Panel that allows the player to search for candy factories. */
    private final CandySearchPanel searchPanel;

    /** Panel that displays the player's profile information. */
    private final PlayerInfoScreen profilePanel;

    /** Sidebar used to navigate between gameplay screens. */
    private final SidebarPanel sidebar;

    /** Label that displays gameplay messages and status updates. */
    private final JLabel status = new JLabel("Explore the world!");

    /** Button used to save the player's current game progress. */
    private JButton saveButton;

    /** Tracks whether the player is currently in Travel mode. */
    private boolean travelMode = true;

    /**
     * Constructs the GamePanel and initializes the gameplay interface.
     * Creates and organizes the different panels, navigation components,
     * bottom bar, and keyboard controls.
     *
     * @param frame the main application frame
     * @param controller the game controller used to manage gameplay
     */
    public GamePanel(MainFrame frame, GameController controller) {

        this.frame = frame;
        this.controller = controller;

        setLayout(new BorderLayout(0, 0));
        setBackground(Ui.BACKGROUND);

        worldPanel = new WorldPanel(this, controller);
        inventoryPanel = new InventoryPanel(controller);
        ordersPanel = new OrdersPanel(controller);
        searchPanel = new CandySearchPanel(controller);
        profilePanel = new PlayerInfoScreen(controller);

        content.setBackground(Ui.CREAM);

        content.add(worldPanel, "world");
        content.add(inventoryPanel, "inventory");
        content.add(ordersPanel, "orders");
        content.add(searchPanel, "search");
        content.add(profilePanel, "profile");

        sidebar = new SidebarPanel(this);

        // TOP HEADER
        JPanel topHeader = new JPanel(new BorderLayout(15, 0));
        topHeader.setBackground(Ui.BACKGROUND);

        topHeader.add(playerInfo, BorderLayout.CENTER);

        topHeader.add(
            sidebar.getTravelButton(),
            BorderLayout.EAST
        );

        add(topHeader, BorderLayout.NORTH);

        // MAIN CONTENT
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);

        // Initially hide the sidebar during Travel mode.
        sidebar.setTravelMode(true);

        installKeys();
    }

    // ==========================================
    // BOTTOM BAR
    // ==========================================

    /**
     * Creates the bottom bar containing the gameplay status,
     * save game button, and quit adventure button.
     *
     * @return the configured bottom bar panel
     */
    private JPanel createBottomBar() {

        JPanel bottom = new JPanel(new BorderLayout());

        bottom.setBackground(Ui.BACKGROUND);
        bottom.setBorder(BorderFactory.createEmptyBorder(
            12, 20, 12, 20
        ));

        status.setForeground(Color.WHITE);
        status.setFont(new Font(
            "Segoe UI", Font.BOLD, 12
        ));

        JLabel controls = new JLabel(
            "WASD / ARROWS     SPACE / ENTER TO INTERACT"
        );

        controls.setForeground(new Color(173, 155, 181));
        controls.setFont(new Font(
            "Segoe UI", Font.PLAIN, 10
        ));

        // SAVE GAME BUTTON

        saveButton = Ui.secondaryButton("SAVE GAME");
        saveButton.setPreferredSize(new Dimension(130, 34));
        saveButton.setVisible(frame.isSaveContinueEnabled());

        saveButton.addActionListener(e -> {

            if (!frame.isSaveContinueEnabled()) {
                Ui.message(this,
                    "Save and Continue is currently disabled in Settings.");
                return;
            }

            if (controller.saveGame()) {
                status.setText(
                    "Progress saved. You can continue later!"
                );
            } else {
                Ui.message(this,
                    "Your game could not be saved. Please try again.");
            }
        });

        // QUIT ADVENTURE BUTTON

        JButton quitButton =
            Ui.secondaryButton("QUIT ADVENTURE");

        quitButton.setPreferredSize(new Dimension(160, 34));

        quitButton.addActionListener(e ->
            frame.quitAdventure()
        );

        JPanel rightControls = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );

        rightControls.setOpaque(false);

        rightControls.add(saveButton);
        rightControls.add(quitButton);

        bottom.add(status, BorderLayout.WEST);
        bottom.add(rightControls, BorderLayout.EAST);

        return bottom;
    }

    // ==========================================
    // KEYBOARD CONTROLS
    // ==========================================

    /**
     * Installs keyboard controls for player movement and interaction.
     * Maps the WASD keys and arrow keys to movement directions,
     * and maps the Space and Enter keys to location interactions.
     */
    private void installKeys() {

        InputMap input = getInputMap(
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        ActionMap actions = getActionMap();

        bind(input, actions, KeyEvent.VK_UP, "up", "up");
        bind(input, actions, KeyEvent.VK_W, "w", "up");

        bind(input, actions, KeyEvent.VK_DOWN, "down", "down");
        bind(input, actions, KeyEvent.VK_S, "s", "down");

        bind(input, actions, KeyEvent.VK_LEFT, "left", "left");
        bind(input, actions, KeyEvent.VK_A, "a", "left");

        bind(input, actions, KeyEvent.VK_RIGHT, "right", "right");
        bind(input, actions, KeyEvent.VK_D, "d", "right");

        // DIAGONAL MOVEMENT (3-STAR UNLOCK)
        bind(input, actions, KeyEvent.VK_Q, "q", "up-left");
        bind(input, actions, KeyEvent.VK_E, "e", "up-right");
        bind(input, actions, KeyEvent.VK_Z, "z", "down-left");
        bind(input, actions, KeyEvent.VK_C, "c", "down-right");

        // SPACE AND ENTER TO INTERACT.
        // A KeyEventDispatcher handles these keys before focused buttons
        // can consume them for their own default Space/Enter actions.
        KeyboardFocusManager.getCurrentKeyboardFocusManager()
            .addKeyEventDispatcher(event -> {
                if (event.getID() != KeyEvent.KEY_PRESSED
                        || !worldPanel.isShowing()) {
                    return false;
                }

                Component focusOwner =
                    KeyboardFocusManager.getCurrentKeyboardFocusManager()
                        .getFocusOwner();

                if (focusOwner == null
                        || !SwingUtilities.isDescendingFrom(focusOwner, this)) {
                    return false;
                }

                int key = event.getKeyCode();

                if (key == KeyEvent.VK_SPACE
                        || key == KeyEvent.VK_ENTER) {
                    interactCurrentLocation();
                    return true;
                }

                return false;
            });
    }

    /**
     * Binds a keyboard key to a specific player movement action.
     *
     * @param input the input map that stores keyboard key mappings
     * @param actions the action map that stores the corresponding actions
     * @param key the keyboard key code to be assigned
     * @param name the identifier used for the key mapping
     * @param direction the movement direction associated with the key
     */
    private void bind(
        InputMap input,
        ActionMap actions,
        int key,
        String name,
        String direction
    ) {

        input.put(KeyStroke.getKeyStroke(key, 0), name);

        actions.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                move(direction);
            }
        });
    }

    // ==========================================
    // MOVEMENT
    // ==========================================

    /**
     * Moves the player in the specified direction if the movement
     * is allowed. Updates the player's sprite direction, gameplay
     * status message, and displayed panels after a successful move.
     *
     * @param direction the direction in which the player will move
     */
    private void move(String direction) {

        if (!travelMode) {
            return;
        }

        if (controller.movePlayer(direction)) {

            // Use existing four-direction sprites for diagonal movement.
            String spriteDirection = direction;

            switch (direction) {
                case "up-left":
                case "up-right":
                    spriteDirection = "up";
                    break;

                case "down-left":
                case "down-right":
                    spriteDirection = "down";
                    break;
            }

            worldPanel.setPlayerDirection(spriteDirection);

            status.setText(
                "You moved " + direction.toUpperCase() + "."
            );

            refreshAll();

        } else {

            status.setText("You cannot move that way.");
        }
    }

    // ==========================================
    // REFRESH
    // ==========================================

    /**
     * Updates the visibility of the Save Game button based on
     * the current Save and Continue setting.
     * Revalidates and repaints the panel after the update.
     */
    public void refreshOptionalFeatureSettings() {

        if (saveButton != null) {
            saveButton.setVisible(frame.isSaveContinueEnabled());
            revalidate();
            repaint();
        }
    }

    /**
     * Refreshes the player's information and all gameplay panels
     * to display the latest game state.
     */
    public void refreshAll() {

        Player p = controller.getGame().getPlayer();

        playerInfo.refresh(
            p,
            controller.getGame().getDayNum()
        );

        worldPanel.refresh();
        inventoryPanel.refresh();
        ordersPanel.refresh();
        searchPanel.refresh();
        profilePanel.refresh();
    }

    // ==========================================
    // CONTENT NAVIGATION
    // ==========================================

    /**
     * Displays the world map screen and updates the active sidebar item
     * and gameplay status message.
     */
    public void showWorld() {
        worldPanel.refresh();
        contentCards.show(content, "world");
        sidebar.setActive("WORLD");
        status.setText("Explore the world!");
    }

    /**
     * Displays the inventory screen and updates the active sidebar item
     * and gameplay status message.
     */
    public void showInventory() {
        inventoryPanel.refresh();
        contentCards.show(content, "inventory");
        sidebar.setActive("INVENTORY");
        status.setText("Manage your collected candies.");
    }

    /**
     * Displays the orders screen and updates the active sidebar item
     * and gameplay status message.
     */
    public void showOrders() {
        ordersPanel.refresh();
        contentCards.show(content, "orders");
        sidebar.setActive("ORDERS");
        status.setText("Check your delivery quests.");
    }

    /**
     * Displays the candy factory search screen and updates
     * the active sidebar item and gameplay status message.
     */
    public void showSearch() {
        searchPanel.refresh();
        contentCards.show(content, "search");
        sidebar.setActive("SEARCH CANDIES");
        status.setText("Discover candy-producing factories.");
    }

    /**
     * Displays the player's profile screen and updates
     * the active sidebar item and gameplay status message.
     */
    public void showProfile() {
        profilePanel.refresh();
        contentCards.show(content, "profile");
        sidebar.setActive("PROFILE");
        status.setText("Your courier profile.");
    }


    /**
     * Exits Travel mode and displays the navigation menu.
     * Player movement and world interactions are disabled
     * until Travel mode is resumed.
     */
    public void exitTravelMode() {
        travelMode = false;
        sidebar.setTravelMode(false);
        revalidate();
        repaint();
    }

    /**
     * Returns to Travel mode and displays the world screen.
     * The player's current world position is preserved.
     */
    public void returnToTravelMode() {
        travelMode = true;
        showWorld();
        sidebar.setTravelMode(true);
        revalidate();
        repaint();
    }

/**
 * Displays the congratulations dialog after the player
 * reaches the maximum star rank and completes all deliveries.
 * Shows the player's final adventure statistics.
 * Returns the player to the main menu after confirmation.
 */

/**
 * Displays the congratulations dialog after the player
 * reaches the maximum star rank and completes all deliveries.
 * Shows the player's final adventure statistics.
 * Returns the player to the main menu after confirmation.
 */
    private void showCompletionDialog() {

        Player player = controller.getGame().getPlayer();

        if (player == null) {
            return;
        }

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Ui.CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(
            20, 25, 20, 25
        ));

        JLabel title = new JLabel("CONGRATULATIONS!");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(Ui.BERRY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "You have completed Candy Courier!"
        );
        subtitle.setFont(Ui.SMALL);
        subtitle.setForeground(Ui.DARK);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(25));

        addFinalStat(panel, "PLAYER NAME", player.getName());

        addFinalStat(panel, "TOTAL XP",
            player.getTotalXP() + " XP");

        addFinalStat(panel, "XP TO NEXT RANK",
            player.getStarRank() == 5
                ? "Maximum rank reached!"
                : String.valueOf(player.getXPNeededForNextRank()));

        addFinalStat(panel, "STAR RANK",
            player.getStarRank() + " Stars");

        addFinalStat(panel, "TOTAL STEPS",
            String.valueOf(player.getTotalSteps()));

        addFinalStat(panel, "DAYS SPENT",
            String.valueOf(controller.getGame().getDayNum()));

        JOptionPane.showMessageDialog(
            frame,
            panel,
            "Adventure Completed",
            JOptionPane.INFORMATION_MESSAGE
        );

        frame.finishCompletedAdventure();
    }


    /**
     * Displays the player's final statistics before
     * officially quitting the current adventure.
     */
    public void showQuitStatsDialog() {

        Player player = controller.getGame().getPlayer();

        if (player == null) {
            return;
        }

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Ui.CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(
            20, 25, 20, 25
        ));

        addFinalStat(panel, "PLAYER NAME", player.getName());

        addFinalStat(panel, "TOTAL XP",
            player.getTotalXP() + " XP");

        addFinalStat(panel, "XP TO NEXT RANK",
            player.getStarRank() == 5
                ? "Maximum rank reached!"
                : String.valueOf(player.getXPNeededForNextRank()));

        addFinalStat(panel, "STAR RANK",
            player.getStarRank() + " Stars");

        addFinalStat(panel, "TOTAL STEPS",
            String.valueOf(player.getTotalSteps()));

        addFinalStat(panel, "DAY NUMBER",
            String.valueOf(controller.getGame().getDayNum()));

        JOptionPane.showMessageDialog(
            frame,
            panel,
            "PLAYER STATISTICS",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Adds a labeled statistic to the final completion dialog.
     *
     * @param panel the panel containing the final statistics
     * @param label the statistic's description
     * @param value the player's final statistic value
     */
    private void addFinalStat(
        JPanel panel,
        String label,
        String value
    ) {
        JLabel heading = new JLabel(label);
        heading.setFont(Ui.SMALL);
        heading.setForeground(Ui.MUTED);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel result = new JLabel(value);
        result.setFont(new Font("Segoe UI", Font.BOLD, 19));
        result.setForeground(Ui.DARK);
        result.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(4));
        panel.add(result);
        panel.add(Box.createVerticalStrut(15));
    }

    // ==========================================
    // RETURN TO MENU
    // ==========================================

    /**
     * Prompts the player to confirm returning to the main menu.
     * Displays a confirmation message based on whether Save and
     * Continue is enabled. Ends the current game session if confirmed.
     */
    public void returnToMenu() {

        boolean confirmed = Ui.confirm(
            this,
            "RETURN TO MENU",

            frame.isSaveContinueEnabled()
                ? "Save your progress and return to the main menu?"
                : "Save and Continue is disabled. Unsaved progress "
                    + "will be lost. Existing saved adventures will remain.",

            frame.isSaveContinueEnabled()
                ? "SAVE AND RETURN"
                : "RETURN",

            "KEEP PLAYING"
        );

        if (confirmed) {
            frame.endSession();
        }
    }

/**
 * Displays a custom dialog for the player's factory interaction.
 *
 * @param factory the factory the player has entered
 * @return true if the player chooses to pick up candy; false otherwise
 */
private boolean showFactoryMenuDialog(Factory factory) {

    JDialog dialog = new JDialog(
        SwingUtilities.getWindowAncestor(this),
        factory.getName(),
        Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

    boolean[] pickUp = {false};

    JPanel root = new JPanel(new BorderLayout(12, 22));
    root.setBackground(Ui.CREAM);
    root.setBorder(BorderFactory.createEmptyBorder(28, 30, 26, 30));

    JLabel title = new JLabel("WELCOME TO " + factory.getName().toUpperCase());
    title.setFont(Ui.TITLE);
    title.setForeground(Ui.BERRY);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel subtitle = new JLabel("What would you like to do?");
    subtitle.setFont(Ui.BODY);
    subtitle.setForeground(Ui.DARK);
    subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

    JPanel heading = new JPanel();
    heading.setOpaque(false);
    heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

    heading.add(title);
    heading.add(Box.createVerticalStrut(10));
    heading.add(subtitle);

    JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
    actions.setOpaque(false);

    JButton pickUpButton = createFactoryMenuButton(
        "PICK UP CANDY", Ui.BERRY
    );

    JButton exitButton = createFactoryMenuButton(
        "EXIT FACTORY", Ui.LAVENDER
    );

    pickUpButton.addActionListener(e -> {
        pickUp[0] = true;
        dialog.dispose();
    });

    exitButton.addActionListener(e -> dialog.dispose());

    actions.add(pickUpButton);
    actions.add(exitButton);

    root.add(heading, BorderLayout.CENTER);
    root.add(actions, BorderLayout.SOUTH);

    dialog.setContentPane(root);
    dialog.setSize(480, 210);
    dialog.setResizable(false);
    dialog.setLocationRelativeTo(this);
    dialog.setVisible(true);

    return pickUp[0];
}

    /**
     * Creates a styled button for the factory interaction dialog.
     *
     * @param text the button label
     * @param background the button background color
     * @return the configured factory menu button
     */
    private JButton createFactoryMenuButton(String text, Color background) {

        JButton button = new JButton(text);

        button.setFont(Ui.SMALL.deriveFont(Font.BOLD));
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ==========================================
    // INTERACTIONS
    // ==========================================

    /**
     * Handles the player's interaction with the building
     * at their current world location.
     * Opens the corresponding dialog for factories, houses,
     * or the player's home, and refreshes the gameplay panels
     * when necessary.
     */
    public void interactCurrentLocation() {

        if (!travelMode) {
            return;
        }

        Building b = controller.getCurrentBuilding();

        if (b instanceof Factory) {

            Factory factory = (Factory) b;

            boolean enter = Ui.styledConfirm(
                frame,
                "FACTORY VISIT",
                factory.getName(),
                "Would you like to enter this factory?",
                "ENTER",
                "STAY OUTSIDE"
            );

            // Declining entry leaves the player on the factory tile.
            if (!enter) {
                status.setText("You stayed outside the factory.");
                return;
            }

        boolean insideFactory = true;

        while (insideFactory) {
            boolean pickUp = showFactoryMenuDialog(factory);

            if (pickUp) {
                FactoryPanel.showDialog(frame, controller, factory);
                refreshAll();
            } else {
                insideFactory = false;
            }
        }

            status.setText("You exited the factory. Keep exploring!");
            refreshAll();

        } else if (b instanceof House) {

            House house = (House) b;

            // Do not trigger another interaction for completed deliveries.
            if (house.isDelivered()) {
                status.setText("This delivery has already been completed!");
                return;
            }

            HousePanel.showDialog(
                frame,
                controller,
                house
            );

            refreshAll();

            if (!controller.getGame().isRunning()) {
                showCompletionDialog();
                return;
            }

        } else if (b instanceof PlayerHome) {

            boolean rest = Ui.confirm(
                this,
                "REST AT HOME",
                "Rest at home and advance to the next day?",
                "REST",
                "CANCEL"
            );

            if (rest) {
                controller.handlePlayerHome(true);
                status.setText("A new day begins!");
                refreshAll();
            }

        } else {

            status.setText(
                "There is nothing to interact with here."
            );
        }
    }
}
