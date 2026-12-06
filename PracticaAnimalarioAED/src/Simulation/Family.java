package Simulation;

import LabMouses.*;

import java.util.List;
import java.util.Random;

public interface Family {

    // Random generator of the posterior simulation

    List<Mouse> listTheMouseReproduced(Random random);

}