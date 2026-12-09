package Simulation;

import LabMouses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Sterile male with one or more females. Case C of the statement: for each
 * fertile female there is a 20 % probability of reproducing with another adult
 * fertile male of the population, chosen at random, who is the biological
 * father (2 to 6 pups). If there is no fertile male, there are no pups.
 * The families are not changed: the other male is only the father of the pups.
 */
public class MaleSterilFamily implements Family {

    /** Case C: number of pups and the probability (%) of each one. */
    private static final int[] SIZES = {2, 3, 4, 5, 6};
    private static final int[] PERCENTS = {15, 20, 35, 20, 10};

    /** Probability (%) of reproducing with another fertile male. */
    private static final int OTHER_FATHER_PERCENT = 20;

    private final Mouse male;
    private final List<Mouse> females;
    private final List<Mouse> fertileMales;   // adult fertile males of the population

    public MaleSterilFamily(Mouse male, List<Mouse> females, List<Mouse> fertileMales) {
        this.male = male;
        this.females = females;
        this.fertileMales = fertileMales;
    }

    @Override
    public List<Mouse> listTheMouseReproduced(Random random) {
        List<Mouse> pups = new ArrayList<>();
        for (Mouse female : females) {
            if (female.isSterile() || fertileMales.isEmpty()) {
                continue;
            }
            if (random.nextInt(100) < OTHER_FATHER_PERCENT) {
                Mouse father = fertileMales.get(random.nextInt(fertileMales.size()));
                pups.addAll(Simulation.litter(father, female, SIZES, PERCENTS, random));
            }
        }
        return pups;
    }

    public Mouse getMale() {
        return male;
    }
}