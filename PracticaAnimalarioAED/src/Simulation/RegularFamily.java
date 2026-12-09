package Simulation;

import LabMouses.Mouse;

import java.util.List;
import java.util.Random;

/**
 * Fertile male with one fertile female.
 * Case A of the statement: litter of 2 to 9 pups.
 */
public class RegularFamily implements Family {

    /** Case A: number of pups and the probability (%) of each one. */
    private static final int[] SIZES = {2, 3, 4, 5, 6, 7, 8, 9};
    private static final int[] PERCENTS = {5, 10, 15, 20, 20, 15, 10, 5};

    private final Mouse male;
    private final Mouse female;

    public RegularFamily(Mouse male, Mouse female) {
        this.male = male;
        this.female = female;
    }

    @Override
    public List<Mouse> listTheMouseReproduced(Random random) {
        return Simulation.litter(male, female, SIZES, PERCENTS, random);
    }
}