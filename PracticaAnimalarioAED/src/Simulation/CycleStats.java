package Simulation;

import LabMouses.*;

import java.util.List;

/**
 * State of a simulated population at the end of a cycle (cycle 0 = start).
 * The groups of males and of females are exclusive: a male with both
 * mutations is only counted as sterile.
 */
public class CycleStats {

    private final int cycle;
    private int total;
    private int males;
    private int females;
    private int malesSterile;
    private int malesPolygamous;      // fertile with the polygamy mutation
    private int malesNormal;          // fertile without the polygamy mutation
    private int femalesNoMutation;
    private int femalesOneMutation;
    private int femalesSterile;       // both X mutated


    /**
     * Counts all the individuals of the population: the adults and the young
     * mice that can't reproduce yet.
     */
    CycleStats(int cycle, List<Mouse> adults, List<Mouse> young) {
        this.cycle = cycle;
        count(adults);
        count(young);
    }

    /** Adds the mice of a list to the counters of their sex and group. */
    private void count(List<Mouse> mice) {
        for (Mouse m : mice) {
            total++;
            if (m.getSex() == Sex.Male) {
                males++;
                if (m.isSterile()) {
                    malesSterile++;
                } else if (m.isPolygamous()) {
                    malesPolygamous++;
                } else {
                    malesNormal++;
                }
            } else {
                females++;
                int mutatedX = 0;
                if (m.getCr1().isMutated()) {
                    mutatedX++;
                }
                if (m.getCr2().isMutated()) {
                    mutatedX++;
                }
                if (mutatedX == 0) {
                    femalesNoMutation++;
                } else if (mutatedX == 1) {
                    femalesOneMutation++;
                } else {
                    femalesSterile++;
                }
            }
        }
    }

    /** Percentage of part over whole; 0 if whole is 0 (no individuals of that group). */
    public static double percent(int part, int whole) {
        if (whole == 0) {
            return 0;                          // avoids dividing by 0
        } else {
            return 100.0 * part / whole;
        }
    }

    public int getCycle() { return cycle; }
    public int getTotal() { return total; }
    public int getMales() { return males; }
    public int getFemales() { return females; }
    public int getMalesSterile() { return malesSterile; }
    public int getMalesPolygamous() { return malesPolygamous; }
    public int getMalesNormal() { return malesNormal; }
    public int getFemalesNoMutation() { return femalesNoMutation; }
    public int getFemalesOneMutation() { return femalesOneMutation; }
    public int getFemalesSterile() { return femalesSterile; }
}