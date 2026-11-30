
package model;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * Stores and manages player records.
 *
 * @author Katelyn and Shaira
 * @version 1.0
 */
public class Leaderboard {

    private ArrayList<PlayerRecord> records;

    public Leaderboard() {
        records = new ArrayList<>();
    }

    public void addRecord(PlayerRecord record) {
        if (record == null) {
            return;
        }

        // Replace the existing record if this player is already listed.
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).getPlayerName()
                    .equalsIgnoreCase(record.getPlayerName())) {
                records.set(i, record);
                sortRecords();
                return;
            }
        }

        // Otherwise, add a new player.
        records.add(record);
        sortRecords();
    }

    public void setRecords(ArrayList<PlayerRecord> records) {
        this.records = new ArrayList<>(records);
        sortRecords();
    }

    public ArrayList<PlayerRecord> getRecords() {
        return new ArrayList<>(records);
    }

    private void sortRecords() {
        records.sort(
            Comparator.comparingInt(PlayerRecord::getStarRank).reversed()
                .thenComparingInt(PlayerRecord::getDaysSpent)
                .thenComparingInt(PlayerRecord::getTotalSteps)
        );
    }
}
