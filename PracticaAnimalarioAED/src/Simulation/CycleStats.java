package Simulation;

import LabMouses.Mouse;
import LabMouses.Sex;

import java.util.List;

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


    CycleStats(int cycle, List<Mouse> adults, List<Mouse> young) {
        this.cycle = cycle;
        count(adults);
        count(young);
    }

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