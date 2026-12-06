package Simulation;

import LabMouses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MaleSterilFamily implements Family {

    private static final int[] SIZES = {2, 3, 4, 5, 6};
    private static final int[] PERCENTS = {15, 20, 35, 20, 10};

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