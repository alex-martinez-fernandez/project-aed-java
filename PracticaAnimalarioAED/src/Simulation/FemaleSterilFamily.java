package Simulation;

import LabMouses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FemaleSterilFamily implements Family {

    private final Mouse male;
    private final List<Mouse> females;

    public FemaleSterilFamily(Mouse male, List<Mouse> females) {
        this.male = male;
        this.females = females;
    }

    @Override
    public List<Mouse> listTheMouseReproduced(Random random) {
        return new ArrayList<>();
    }

    public List<Mouse> getFemales() {
        return females;
    }
}