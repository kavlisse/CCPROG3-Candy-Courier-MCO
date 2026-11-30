package view;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import persistence.GameSaveFileHandler.SaveSlotInfo;

/** Lets the player choose which locally saved adventure to resume or delete. */
public class SaveSelectionPanel extends JPanel {
    private final MainFrame frame;
    private final JPanel list = new JPanel();
    private final JLabel status = Ui.smallLabel("Choose an adventure to continue.");

    public SaveSelectionPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(18, 18));
        setBackground(Ui.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(28, 34, 28, 34));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel eyebrow = Ui.eyebrow("YOUR SAVED ADVENTURES");
        eyebrow.setForeground(Ui.PINK);
        header.add(eyebrow);
        header.add(Box.createVerticalStrut(6));
        JLabel title = Ui.heading("Continue Adventure");
        title.setForeground(Color.WHITE);
        header.add(title);
        header.add(Box.createVerticalStrut(5));
        JLabel subtitle = Ui.smallLabel("Select a courier to pick up where they left off.");
        subtitle.setForeground(new Color(205, 190, 210));
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        JButton back = Ui.darkButton("BACK TO MENU");
        back.addActionListener(e -> frame.showMenu());
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(status, BorderLayout.WEST);
        footer.add(back, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
        refreshSaves();
    }

    public void refreshSaves() {
        list.removeAll();
        ArrayList<SaveSlotInfo> saves = frame.getController().getSavedGames();
        if (saves.isEmpty()) {
            JLabel empty = Ui.smallLabel("No saved adventures yet. Start a new adventure first.");
            empty.setForeground(new Color(205, 190, 210));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            list.add(Box.createVerticalGlue());
            list.add(empty);
            list.add(Box.createVerticalGlue());
            status.setText("0 saved adventures");
        } else {
            for (SaveSlotInfo save : saves) {
                list.add(createSaveCard(save));
                list.add(Box.createVerticalStrut(12));
            }
            status.setText(saves.size() + " saved adventure(s)");
        }
        list.revalidate();
        list.repaint();
    }

    private JPanel createSaveCard(SaveSlotInfo save) {
        JPanel card = Ui.darkCard();
        card.setLayout(new BorderLayout(18, 8));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        card.setPreferredSize(new Dimension(760, 112));

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(save.getPlayerName());
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 19));
        JLabel stats = new JLabel("Day " + save.getDay()
            + "     |     Star Rank " + save.getStarRank()
            + "     |     " + save.getTotalSteps() + " steps");
        stats.setForeground(new Color(215, 199, 218));
        stats.setFont(Ui.SMALL);
        JLabel saved = new JLabel("Last saved: " + save.getLastSavedText());
        saved.setForeground(new Color(173, 155, 181));
        saved.setFont(Ui.SMALL);
        details.add(name);
        details.add(Box.createVerticalStrut(5));
        details.add(stats);
        details.add(Box.createVerticalStrut(4));
        details.add(saved);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 18));
        actions.setOpaque(false);
        JButton resume = Ui.button("CONTINUE");
        JButton delete = Ui.darkButton("DELETE");
        resume.addActionListener(e -> frame.continueGame(save.getPlayerName()));
        delete.addActionListener(e -> {
            boolean confirmed = Ui.confirm(this, "DELETE SAVED ADVENTURE",
                "Permanently delete " + save.getPlayerName()
                    + "'s saved progress? This cannot be undone.",
                "DELETE SAVE", "CANCEL");
            if (confirmed) {
                if (!frame.getController().deleteSavedGame(save.getPlayerName())) {
                    Ui.message(this, "The save could not be deleted.");
                }
                refreshSaves();
                frame.refreshMenuButtons();
            }
        });
        actions.add(resume);
        actions.add(delete);
        card.add(details, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }
}
