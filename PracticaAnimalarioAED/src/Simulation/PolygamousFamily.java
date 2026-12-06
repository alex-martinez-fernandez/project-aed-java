package Simulation;

import LabMouses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PolygamousFamily implements Family {

    private static final int[] SIZES = {2, 3, 4, 5, 6, 7, 8};
    private static final int[] PERCENTS = {10, 15, 20, 15, 15, 20, 5};

    private final Mouse male;
    private final List<Mouse> females;

    public PolygamousFamily(Mouse male, List<Mouse> females) {
        this.male = male;
        this.females = females;
    }

    @Override
    public List<Mouse> listTheMouseReproduced(Random random) {
        List<Mouse> pups = new ArrayList<>();
        for (Mouse female : females) {
            if (!female.isSterile()) {
                pups.addAll(Simulation.litter(male, female, SIZES, PERCENTS, random));
            }
        }
        return pups;
    }
}