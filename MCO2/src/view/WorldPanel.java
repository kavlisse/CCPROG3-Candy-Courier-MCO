
package view;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

import controller.GameController;
import model.*;

/**
 * Displays the game's world map and allows the player to interact
 * with their current location.
 * Handles map generation, building icons, player positioning,
 * directional movement, and player sprite animation.
 * @author Katelyn and Shaira
 * @version 3.0 s
 */
public class WorldPanel extends JPanel {

    /** The parent game panel used to access location interactions. */
    private final GamePanel parent;

    /** The game controller used to retrieve game and world information. */
    private final GameController controller;

    /** The panel containing the individual world map tiles. */
    private final JPanel grid = new JPanel();

    /** The current direction the player sprite is facing. */
    private String playerDirection = "down";

    // PLAYER ANIMATION

    /** The current animation frame displayed for the player sprite. */
    private int animationFrame = 0;

    /** Timer responsible for updating the player's walking animation. */
    private Timer animationTimer;

    /** Color used for ordinary grass tiles on the world map. */
    private static final Color GRASS =
        new Color(119, 176, 111);

    /** Color used for factory locations on the world map. */
    private static final Color FACTORY =
        new Color(245, 190, 211);

    /** Color used for house locations on the world map. */
    private static final Color HOUSE =
        new Color(216, 204, 241);

    /** Color used for the player's home location on the world map. */
    private static final Color HOME =
        new Color(248, 219, 169);

    /** Color used to highlight the player's current map tile. */
    private static final Color PLAYER =
        new Color(81, 47, 96);

    /** Color used for the border around the player's current map tile. */
    private static final Color PLAYER_BORDER =
        new Color(255, 235, 245);

    /** Background color of the world map panel. */
    private static final Color BACKGROUND =
        new Color(29, 21, 38);

    /** Dark color used for building icons and their labels. */
    private static final Color ICON_DARK =
        new Color(81, 47, 96);

    /**
     * Constructs the world map panel.
     * Initializes the panel layout, background, borders, heading,
     * subtitle, and map container where the world grid is displayed.
     *
     * @param parent the parent game panel used for location interactions
     * @param controller the game controller providing access to game data
     */
    public WorldPanel(
        GamePanel parent,
        GameController controller
    ) {
        this.parent = parent;
        this.controller = controller;

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        setBorder(BorderFactory.createEmptyBorder(
            10, 12, 10, 12
        ));

        // HEADER

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        heading.setBorder(BorderFactory.createEmptyBorder(
            0, 4, 5, 4
        ));

        JLabel title = new JLabel("WORLD MAP");
        title.setFont(new Font(
            "Segoe UI", Font.BOLD, 21
        ));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Explore locations and complete delivery quests."
        );

        subtitle.setFont(Ui.SMALL);
        subtitle.setForeground(
            new Color(184, 166, 190)
        );

        JPanel headingText = new JPanel();
        headingText.setOpaque(false);

        headingText.setLayout(new BoxLayout(
            headingText, BoxLayout.Y_AXIS
        ));

        headingText.add(title);
        headingText.add(Box.createVerticalStrut(2));
        headingText.add(subtitle);

        heading.add(
            headingText,
            BorderLayout.WEST
        );

        // MAP GRID

        grid.setOpaque(false);

        JPanel mapContainer = new JPanel(
            new BorderLayout()
        );

        mapContainer.setBackground(
            new Color(39, 52, 42)
        );

        mapContainer.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(75, 89, 72), 1
                ),
                BorderFactory.createEmptyBorder(
                    7, 7, 7, 7
                )
            )
        );

        mapContainer.add(
            grid,
            BorderLayout.CENTER
        );

        add(heading, BorderLayout.NORTH);
        add(mapContainer, BorderLayout.CENTER);
    }

    // UPDATE PLAYER DIRECTION AND ANIMATION

    /**
     * Updates the direction the player is facing and plays
     * a short walking animation.
     * Stops any previously running animation timer, resets the
     * animation frame, and updates the map until the animation ends.
     *
     * @param direction the direction the player should face
     */
    public void setPlayerDirection(String direction) {

        playerDirection = direction;

        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        animationFrame = 0;

        final int[] framesPlayed = {0};

        animationTimer = new Timer(120, e -> {

            animationFrame++;
            framesPlayed[0]++;

            grid.repaint();

            if (framesPlayed[0] >= 3) {
                animationTimer.stop();
                animationFrame = 0;
                grid.repaint();
            }
        });

        animationTimer.start();
    }

    // REFRESH MAP

    /**
     * Rebuilds the world map using the current game state.
     * Retrieves the player and world data, determines the type of
     * building at each grid position, creates the corresponding tiles,
     * displays the appropriate icons and labels, and highlights
     * the player's current location.
     * If the player or world data is unavailable, the grid is cleared
     * and repainted without generating map tiles.
     */
    public void refresh() {

        grid.removeAll();

        Player p = controller.getGame().getPlayer();
        World w = controller.getGame().getWorld();

        if (p == null || w == null) {
            grid.revalidate();
            grid.repaint();
            return;
        }

        int n = w.getGridSize();

        grid.setLayout(
            new GridLayout(n, n, 5, 5)
        );

        for (int r = 0; r < n; r++) {

            for (int col = 0; col < n; col++) {

                Building building =
                    w.getBuildingAt(r, col);

                boolean isPlayer =
                    p.getRow() == r &&
                    p.getColumn() == col;

                Color tileColor = GRASS;

                int iconType = MapIcon.NONE;

                String name = "";

                // BUILDING TYPES

                if (building instanceof PlayerHome) {

                    tileColor = HOME;
                    iconType = MapIcon.HOME;
                    name = building.getName();

                } else if (building instanceof Factory) {

                    tileColor = FACTORY;
                    iconType = MapIcon.FACTORY;
                    name = building.getName();

                } else if (building instanceof House) {

                    tileColor = HOUSE;
                    iconType = MapIcon.HOUSE;
                    name = building.getName();
                }

                // PLAYER OVERRIDES LOCATION ICON

                if (isPlayer) {

                    tileColor = PLAYER;
                    iconType = MapIcon.PLAYER;
                    name = "";
                }

                // CREATE TILE

                JButton tile = new JButton();

                tile.setLayout(
                    new BorderLayout(2, 4)
                );

                tile.setBackground(tileColor);
                tile.setOpaque(true);

                tile.setFocusPainted(false);
                tile.setContentAreaFilled(true);
                tile.setBorderPainted(true);

                tile.setCursor(
                    Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                    )
                );

                tile.setMargin(
                    new Insets(8, 5, 8, 5)
                );

                tile.setBorder(
                    BorderFactory.createLineBorder(
                        new Color(255, 255, 255, 125),
                        2
                    )
                );

                // DISPLAY ICONS

                if (iconType != MapIcon.NONE) {

                    MapIcon icon = new MapIcon(
                        iconType,
                        isPlayer ? playerDirection : "down"
                    );

                    tile.add(
                        icon,
                        BorderLayout.CENTER
                    );

                    if (!isPlayer) {

                        JLabel label = new JLabel(
                            name,
                            SwingConstants.CENTER
                        );

                        label.setFont(new Font(
                            "Segoe UI", Font.BOLD, 10
                        ));

                        label.setForeground(ICON_DARK);

                        tile.add(
                            label,
                            BorderLayout.SOUTH
                        );
                    }
                }

                // PLAYER HIGHLIGHT

                if (isPlayer) {

                    tile.setMargin(new Insets(0, 0, 0, 0));

                    tile.setBorder(
                        BorderFactory.createLineBorder(PLAYER_BORDER, 2)
                    );
                }

                // INTERACTION

                final int row = r;
                final int column = col;

                tile.addActionListener(e -> {

                    if (p.getRow() == row
                            && p.getColumn() == column) {

                        parent.interactCurrentLocation();
                    }
                });

                grid.add(tile);
            }
        }

        grid.revalidate();
        grid.repaint();
    }

    // ==========================================
    // CUSTOM MAP ICONS
    // ==========================================

    /**
     * A custom Swing component responsible for drawing the icons
     * displayed on the world map.
     * Supports factory, house, home, and player icons using
     * custom Graphics2D drawing operations.
     */
    private class MapIcon extends JComponent {

        /** Constant representing an empty tile with no icon. */
        static final int NONE = 0;

        /** Constant identifying a factory icon. */
        static final int FACTORY = 1;

        /** Constant identifying a house icon. */
        static final int HOUSE = 2;

        /** Constant identifying the player's home icon. */
        static final int HOME = 3;

        /** Constant identifying the player sprite icon. */
        static final int PLAYER = 4;

        /** The type of map icon to display. */
        private final int type;

        /** The direction the player sprite should face. */
        private final String direction;

        /**
         * Constructs a map icon with the specified type and direction.
         * Sets the preferred and minimum dimensions of the component
         * and makes its background transparent.
         *
         * @param type the type of map icon to display
         * @param direction the direction used when displaying the player sprite
         */
        MapIcon(int type, String direction) {

            this.type = type;
            this.direction = direction;

            setPreferredSize(
                new Dimension(76, 76)
            );

            setMinimumSize(
                new Dimension(40, 40)
            );

            setOpaque(false);
        }

        /**
         * Paints the appropriate map icon based on its assigned type.
         * Enables antialiasing and bilinear interpolation to improve
         * the appearance of the custom graphics.
         *
         * @param g the Graphics context used to paint the component
         */
        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 =
                (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            switch (type) {

                case FACTORY:
                    drawFactory(g2, cx, cy);
                    break;

                case HOUSE:
                case HOME:
                    drawHouse(g2, cx, cy);
                    break;

                case PLAYER:
                    drawPlayer(g2, cx, cy);
                    break;
            }

            g2.dispose();
        }

        // FACTORY ICON

        /**
         * Draws the factory icon using custom geometric shapes.
         * Includes the main building, chimneys, windows,
         * and decorative chimney details.
         *
         * @param g2 the Graphics2D context used for drawing
         * @param cx the horizontal center coordinate of the icon
         * @param cy the vertical center coordinate of the icon
         */
        private void drawFactory(
            Graphics2D g2,
            int cx,
            int cy
        ) {

            g2.setColor(ICON_DARK);

            // Main building

            g2.fillRoundRect(
                cx - 15, cy - 1,
                29, 19,
                3, 3
            );

            // Left chimney

            g2.fillRect(
                cx - 13, cy - 17,
                6, 18
            );

            // Center chimney

            g2.fillRect(
                cx - 3, cy - 12,
                6, 13
            );

            // Windows

            g2.setColor(Ui.PINK);

            g2.fillRect(
                cx - 10, cy + 5,
                4, 5
            );

            g2.fillRect(
                cx, cy + 5,
                4, 5
            );

            g2.fillRect(
                cx + 8, cy + 5,
                4, 5
            );

            // Chimney detail

            g2.setColor(Ui.GOLD);

            g2.fillRect(
                cx - 11, cy - 14,
                2, 3
            );

            g2.fillRect(
                cx - 1, cy - 9,
                2, 3
            );
        }

        // HOUSE ICON

        /**
         * Draws a house icon using a polygon roof, rounded building body,
         * and a decorative door.
         *
         * @param g2 the Graphics2D context used for drawing
         * @param cx the horizontal center coordinate of the icon
         * @param cy the vertical center coordinate of the icon
         */
        private void drawHouse(
            Graphics2D g2,
            int cx,
            int cy
        ) {

            g2.setColor(ICON_DARK);

            // Roof

            Polygon roof = new Polygon();

            roof.addPoint(cx - 19, cy - 1);
            roof.addPoint(cx, cy - 19);
            roof.addPoint(cx + 19, cy - 1);

            g2.fillPolygon(roof);

            // House body

            g2.fillRoundRect(
                cx - 13, cy - 2,
                26, 21,
                3, 3
            );

            // Door

            g2.setColor(Ui.LAVENDER);

            g2.fillRoundRect(
                cx - 4, cy + 7,
                8, 12,
                2, 2
            );
        }

        // BLUE COURIER SPRITE

        /**
         * Draws the player's courier sprite using the current animation
         * frame and facing direction retrieved from PlayerSprite.
         * Removes transparent padding before scaling the sprite to make
         * the character more visible while preserving its proportions.
         *
         * @param g2 the Graphics2D context used for drawing the sprite
         * @param cx the horizontal center coordinate of the icon
         * @param cy the vertical center coordinate of the icon
         */
        private void drawPlayer(
            Graphics2D g2,
            int cx,
            int cy
        ) {
            BufferedImage frame = PlayerSprite.getFrame(
                direction,
                animationFrame
            );

            if (frame == null) {
                return;
            }

            // Find the visible boundaries of the sprite
            int minX = frame.getWidth();
            int minY = frame.getHeight();
            int maxX = -1;
            int maxY = -1;

            for (int y = 0; y < frame.getHeight(); y++) {
                for (int x = 0; x < frame.getWidth(); x++) {

                    int alpha = (frame.getRGB(x, y) >>> 24) & 0xFF;

                    if (alpha > 10) {
                        minX = Math.min(minX, x);
                        minY = Math.min(minY, y);
                        maxX = Math.max(maxX, x);
                        maxY = Math.max(maxY, y);
                    }
                }
            }

            if (maxX < minX || maxY < minY) {
                return;
            }

            // Remove transparent padding
            frame = frame.getSubimage(
                minX,
                minY,
                maxX - minX + 1,
                maxY - minY + 1
            );

            // Scale the sprite while preserving its proportions
            int availableWidth = Math.max(1, getWidth() - 12);
            int availableHeight = Math.max(1, getHeight() - 12);

            double scale = Math.min(
                (double) availableWidth / frame.getWidth(),
                (double) availableHeight / frame.getHeight()
            );

            int width = Math.max(1, (int) (frame.getWidth() * scale));
            int height = Math.max(1, (int) (frame.getHeight() * scale));

            int x = cx - width / 2;
            int y = cy - height / 2;

            g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
            );

            g2.drawImage(
                frame,
                x,
                y,
                width,
                height,
                null
            );
        }
    }   
}

