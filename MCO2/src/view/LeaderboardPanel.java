
package view;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import controller.LeaderboardController;
import model.PlayerRecord;

public class LeaderboardPanel extends JPanel {

    private final LeaderboardController controller;
    private final DefaultTableModel model;

    private final JLabel status =
        Ui.smallLabel("Loading courier rankings...");

    public LeaderboardPanel(LeaderboardController controller) {
        this(controller, null);
    }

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
        setBackground(Ui.CREAM);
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

        table.setRowHeight(55);
        table.setFont(Ui.BODY);
        table.setForeground(Ui.DARK);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(Ui.BLUSH);
        table.setSelectionForeground(Ui.DARK);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(Ui.BORDER);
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
        table.getTableHeader().setForeground(Ui.MUTED);
        table.getTableHeader().setBackground(Ui.BLUSH);
        table.getTableHeader().setPreferredSize(
            new Dimension(0, 44)
        );
        table.getTableHeader().setReorderingAllowed(false);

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
                            new Color(255, 244, 214)
                        );
                    } else if (row == 1) {
                        component.setBackground(
                            new Color(239, 239, 245)
                        );
                    } else if (row == 2) {
                        component.setBackground(
                            new Color(250, 231, 218)
                        );
                    } else if (row % 2 == 0) {
                        component.setBackground(Color.WHITE);
                    } else {
                        component.setBackground(
                            new Color(255, 248, 251)
                        );
                    }

                    component.setForeground(Ui.DARK);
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

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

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
