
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

    /**
     * Constructs a Leaderboard with an empty list of player records.
     */
    public Leaderboard() {
        records = new ArrayList<>();
    }

    /**
     * Adds a player record to the leaderboard.
     * If the player already has a record, it is replaced.
     * Records are sorted after the update.
     *
     * @param record the player record to add
     */
    public void addRecord(PlayerRecord record) {
        if (record == null) {
            return;
        }

        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).getPlayerName()
                    .equalsIgnoreCase(record.getPlayerName())) {
                records.set(i, record);
                sortRecords();
                return;
            }
        }

        records.add(record);
        sortRecords();
    }

    /**
     * Replaces the current leaderboard records with the provided records.
     * The records are sorted after being set.
     *
     * @param records the list of player records to store
     */
    public void setRecords(ArrayList<PlayerRecord> records) {
        this.records = new ArrayList<>(records);
        sortRecords();
    }

    /**
     * Retrieves all player records from the leaderboard.
     *
     * @return a copy of the leaderboard records
     */
    public ArrayList<PlayerRecord> getRecords() {
        return new ArrayList<>(records);
    }

    /**
     * Sorts the leaderboard by star rank in descending order,
     * days spent in ascending order, and total steps in ascending order.
     */
    private void sortRecords() {
        records.sort(
            Comparator.comparingInt(PlayerRecord::getStarRank).reversed()
                .thenComparingInt(PlayerRecord::getDaysSpent)
                .thenComparingInt(PlayerRecord::getTotalSteps)
        );
    }
}
