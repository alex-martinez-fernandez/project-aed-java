package Simulation;

import LabMouses.*;

import java.util.List;
import java.util.Random;

/**
 * Family of one reproduction cycle: one male and one or more females.
 * It is only a contract: every kind of family must say which pups it
 * produces in a cycle, and each class that implements it does it with its
 * own rule (RegularFamily, PolygamousFamily, MaleSterilFamily,
 * FemaleSterilFamily). The simulation only works with Family (polymorphism).
 */
public interface Family {

    /**
     * Calculates the pups of this family in one cycle.
     *
     * @param random random generator of the simulation
     * @return a new list with the pups (empty if there are none)
     */
    List<Mouse> listTheMouseReproduced(Random random);

}