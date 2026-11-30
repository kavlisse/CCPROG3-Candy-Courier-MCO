
package view;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import controller.LeaderboardController;
import model.PlayerRecord;

/**
 * Displays the leaderboard rankings of players in Candy Courier.
 * Presents player records in a table containing their rank, name,
 * star rank, days spent, and total steps.
 *
 * @author Katelyn and Shaira
 * @version 3.0
 */
public class LeaderboardPanel extends JPanel {

    /** The controller responsible for loading and retrieving leaderboard records. */
    private final LeaderboardController controller;

    /** The table model that stores the leaderboard data displayed in the table. */
    private final DefaultTableModel model;

    /** Displays the current status of the leaderboard. */
    private final JLabel status =
        Ui.smallLabel("Loading courier rankings...");

    /**
     * Constructs the leaderboard panel using the specified controller.
     * Initializes the panel without a back button.
     *
     * @param controller the controller used to manage leaderboard records
     */
    public LeaderboardPanel(LeaderboardController controller) {
        this(controller, null);
    }

    /**
     * Constructs the leaderboard panel and initializes its table,
     * header, footer, and navigation buttons.
     * Loads and displays the current leaderboard records.
     *
     * @param controller the controller used to manage leaderboard records
     * @param onBack the action executed when the back button is clicked,
     *               or null if no back button should be displayed
     * @throws IllegalArgumentException if the supplied controller is null
     */
    public LeaderboardPanel(
        LeaderboardController controller,
        Runnable onBack
    ) {
        if (controller == null) {
            throw new IllegalArgumentException(
                "LeaderboardController cannot be null."
            );
        }

        this.controller = controller;

        setLayout(new BorderLayout(18, 18));
        setBackground(Ui.BACKGROUND);
        setBorder(new EmptyBorder(25, 28, 25, 28));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(
            titleGroup, BoxLayout.Y_AXIS
        ));

        titleGroup.add(Ui.eyebrow("COURIER HALL OF FAME"));
        titleGroup.add(Box.createVerticalStrut(5));
        titleGroup.add(Ui.heading("Leaderboard"));

        JLabel subtitle = Ui.smallLabel(
            "The best couriers and their adventures."
        );

        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(subtitle);

        header.add(titleGroup, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // TABLE
        String[] columns = {
            "RANK", "PLAYER", "STAR RANK", "DAYS", "TOTAL STEPS"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(model);

        Color tableBackground = new Color(48, 33, 55);
        Color alternateRow = new Color(57, 40, 65);
        Color headerBackground = new Color(39, 25, 46);
        Color selectedBackground = new Color(112, 57, 91);

        table.setRowHeight(55);
        table.setFont(Ui.BODY);
        table.setForeground(Color.WHITE);
        table.setBackground(tableBackground);
        table.setSelectionBackground(selectedBackground);
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(83, 62, 91));
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFocusable(false);
        table.setRowSelectionAllowed(true);
        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        // TABLE HEADER
        table.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 11)
        );
        table.getTableHeader().setForeground(
            new Color(220, 194, 218)
        );
        table.getTableHeader().setBackground(headerBackground);
        table.getTableHeader().setPreferredSize(
            new Dimension(0, 44)
        );
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBorder(
            BorderFactory.createEmptyBorder()
        );

        // COLUMN WIDTHS
        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);

        // CUSTOM CELL RENDERER
        DefaultTableCellRenderer renderer =
            new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
            ) {
                Component component =
                    super.getTableCellRendererComponent(
                        table, value, isSelected,
                        hasFocus, row, column
                    );

                setBorder(new EmptyBorder(0, 12, 0, 12));

                if (column == 0 ||
                    column == 2 ||
                    column == 3 ||
                    column == 4) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                if (!isSelected) {
                    if (row == 0) {
                        component.setBackground(
                            new Color(91, 62, 91)
                        );
                    } else if (row == 1) {
                        component.setBackground(
                            new Color(70, 54, 78)
                        );
                    } else if (row == 2) {
                        component.setBackground(
                            new Color(81, 55, 70)
                        );
                    } else if (row % 2 == 0) {
                        component.setBackground(tableBackground);
                    } else {
                        component.setBackground(alternateRow);
                    }

                    component.setForeground(Color.WHITE);
                }

                if (column == 0) {
                    setFont(new Font(
                        "Segoe UI", Font.BOLD, 14
                    ));
                } else if (column == 1) {
                    setFont(new Font(
                        "Segoe UI", Font.BOLD, 13
                    ));
                } else {
                    setFont(Ui.BODY);
                }

                return component;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel()
                .getColumn(i)
                .setCellRenderer(renderer);
        }

        // SCROLL PANE
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(tableBackground);
        scroll.getViewport().setBackground(tableBackground);
        scroll.getVerticalScrollBar().setBackground(tableBackground);
        scroll.getHorizontalScrollBar().setBackground(tableBackground);

        add(scroll, BorderLayout.CENTER);

        // BUTTONS
        JButton refresh = Ui.secondaryButton("REFRESH");
        refresh.addActionListener(
            e -> refreshLeaderboard()
        );

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        buttons.setOpaque(false);

        if (onBack != null) {
            JButton back = Ui.darkButton("BACK");
            back.addActionListener(e -> onBack.run());
            buttons.add(back);
        }

        buttons.add(refresh);

        // FOOTER
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(status, BorderLayout.WEST);
        footer.add(buttons, BorderLayout.EAST);

        add(footer, BorderLayout.SOUTH);

        refreshLeaderboard();
    }

    /**
     * Reloads the leaderboard records from the controller.
     * Clears the existing table entries, adds the updated player rankings,
     * and updates the status label based on the number of available records.
     */
    public void refreshLeaderboard() {

        controller.loadLeaderboard();
        model.setRowCount(0);

        ArrayList<PlayerRecord> records =
            controller.getLeaderboard();

        int rank = 1;

        for (PlayerRecord r : records) {
            model.addRow(new Object[] {
                rank++,
                r.getPlayerName(),
                r.getStarRank(),
                r.getDaysSpent(),
                r.getTotalSteps()
            });
        }

        status.setText(
            records.isEmpty()
                ? "No leaderboard records yet."
                : records.size() + " courier record(s)"
        );
    }
}
