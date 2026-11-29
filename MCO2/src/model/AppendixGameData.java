package model;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Stores the factory and house definitions read from Appendices C and D.
 * These definitions contain the same values as the built-in base game data.
 */
public class AppendixGameData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Factory definitions used when a player reaches their introduction rank. */
    private final ArrayList<FactoryDefinition> factories;

    /** House definitions used when a player reaches their introduction rank. */
    private final ArrayList<HouseDefinition> houses;

    /**
     * Constructs appendix game data.
     *
     * @param factories the factory definitions
     * @param houses the house definitions
     */
    public AppendixGameData(ArrayList<FactoryDefinition> factories,
                            ArrayList<HouseDefinition> houses) {
        this.factories = new ArrayList<>(factories);
        this.houses = new ArrayList<>(houses);
    }

    /**
     * Returns all factory definitions.
     *
     * @return a copy of the factory definitions
     */
    public ArrayList<FactoryDefinition> getFactories() {
        return new ArrayList<>(factories);
    }

    /**
     * Returns all house definitions.
     *
     * @return a copy of the house definitions
     */
    public ArrayList<HouseDefinition> getHouses() {
        return new ArrayList<>(houses);
    }

    /**
     * Stores the static information for one factory from Appendix C.
     */
    public static class FactoryDefinition implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String name;
        private final int introducedRank;
        private final int row;
        private final int column;
        private final Candy[] allowedCandies;

        /**
         * Constructs a factory definition.
         *
         * @param name the factory name
         * @param introducedRank the star rank at which it appears
         * @param row the introduction row
         * @param column the introduction column
         * @param allowedCandies the candies it can produce
         */
        public FactoryDefinition(String name, int introducedRank,
                                 int row, int column, Candy[] allowedCandies) {
            this.name = name;
            this.introducedRank = introducedRank;
            this.row = row;
            this.column = column;
            this.allowedCandies = allowedCandies.clone();
        }

        public String getName() { return name; }
        public int getIntroducedRank() { return introducedRank; }
        public int getRow() { return row; }
        public int getColumn() { return column; }
        public Candy[] getAllowedCandies() { return allowedCandies.clone(); }
    }

    /**
     * Stores the static order information for one house from Appendix D.
     */
    public static class HouseDefinition implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String name;
        private final int introducedRank;
        private final int accomplishableRank;
        private final int row;
        private final int column;
        private final int xpReward;
        private final Candy[] requiredCandies;
        private final int[] requiredQuantities;

        /**
         * Constructs a house definition.
         *
         * @param name the house name
         * @param introducedRank the star rank at which it appears
         * @param accomplishableRank the star rank at which its order can be completed
         * @param row the introduction row
         * @param column the introduction column
         * @param xpReward the XP reward for delivery
         * @param requiredCandies the required candy types and flavors
         * @param requiredQuantities the quantity for each candy requirement
         */
        public HouseDefinition(String name, int introducedRank,
                              int accomplishableRank, int row, int column,
                              int xpReward, Candy[] requiredCandies,
                              int[] requiredQuantities) {
            this.name = name;
            this.introducedRank = introducedRank;
            this.accomplishableRank = accomplishableRank;
            this.row = row;
            this.column = column;
            this.xpReward = xpReward;
            this.requiredCandies = requiredCandies.clone();
            this.requiredQuantities = requiredQuantities.clone();
        }

        public String getName() { return name; }
        public int getIntroducedRank() { return introducedRank; }
        public int getAccomplishableRank() { return accomplishableRank; }
        public int getRow() { return row; }
        public int getColumn() { return column; }
        public int getXPReward() { return xpReward; }
        public Candy[] getRequiredCandies() { return requiredCandies.clone(); }
        public int[] getRequiredQuantities() { return requiredQuantities.clone(); }
    }
}
