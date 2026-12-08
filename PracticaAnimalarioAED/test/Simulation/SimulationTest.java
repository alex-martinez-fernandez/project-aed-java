package Simulation;

import LabMouses.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class SimulationTest {

    private static List<Mouse> mice(int n, Sex sex, boolean mut1, boolean mut2) {
        List<Mouse> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            list.add(new Mouse(sex, mut1, mut2));
        }
        return list;
    }

    private static Population population(List<Mouse> mice) {
        Population p = new Population("Test", "Ana", 45);
        for (Mouse m : mice) {
            p.addMouse(m);
        }
        return p;
    }

    private static Simulation run(Population p, int cycles, long seed) {
        Simulation sim = new Simulation(new Random(seed));
        sim.run(p, cycles);
        return sim;
    }

    @Test
    @DisplayName("Ningun raton esta en dos familias del mismo ciclo")
    void noMouseIsRepeated() {
        Simulation sim = new Simulation(new Random(7));
        List<List<Mouse>> groups = sim.formGroups(mice(10, Sex.Male, false, true), mice(40, Sex.Female, false, false));
        Set<Mouse> seen = new HashSet<>();
        for (List<Mouse> group : groups) {
            for (Mouse m : group) {
                assertTrue(seen.add(m), "mouse repeated");
            }
        }
        assertEquals(10, groups.size());
    }

    @Test
    @DisplayName("Cada familia es del tipo que le corresponde")
    void kindOfFamily() {
        Mouse fertile = new Mouse(Sex.Male, false, false);
        Mouse sterile = new Mouse(Sex.Male, true, false);
        Mouse female = new Mouse(Sex.Female, false, false);
        Mouse sterileFemale = new Mouse(Sex.Female, true, true);
        List<Mouse> none = new ArrayList<>();
        assertTrue(Simulation.createFamily(fertile, List.of(female), none) instanceof RegularFamily);
        assertTrue(Simulation.createFamily(fertile, List.of(female, sterileFemale), none) instanceof PolygamousFamily);
        assertTrue(Simulation.createFamily(sterile, List.of(female), none) instanceof MaleSterilFamily);
        assertTrue(Simulation.createFamily(fertile, List.of(sterileFemale), none) instanceof FemaleSterilFamily);
    }

    @Test
    @DisplayName("Una cria del ciclo k no se reproduce en k+1, pero si en k+2")
    void maturity() {
        boolean grewInCycle3 = false;
        for (int seed = 0; seed < 30; seed++) {
            List<Mouse> couple = mice(1, Sex.Male, false, false);
            couple.addAll(mice(1, Sex.Female, false, false));
            // cycles 1 and 2: only the initial couple reproduces (at most 9 pups each time)
            assertTrue(run(population(couple), 2, seed).getFinalSize() <= 2 + 9 + 9);
            if (run(population(couple), 3, seed).getFinalSize() > 2 + 9 + 9 + 9) {
                grewInCycle3 = true;              // in cycle 3 the pups of cycle 1 reproduce too
            }
        }
        assertTrue(grewInCycle3);
    }

    @Test
    @DisplayName("La misma semilla da el mismo resultado")
    void sameSeedSameResult() {
        Population initial = new Population(new DataPopulation(50, 50, 20, 40, 20, 270), new Random(3));
        Simulation a = run(initial, 6, 11);
        Simulation b = run(initial, 6, 11);
        assertEquals(a.getCycles().size(), b.getCycles().size());
        for (int i = 0; i < a.getCycles().size(); i++) {
            assertEquals(a.getCycles().get(i).getTotal(), b.getCycles().get(i).getTotal());
        }
    }

    @Test
    @DisplayName("El limite de 20000 detiene la repeticion sin añadir la camada parcial")
    void safetyLimit() {
        List<Mouse> initial = mice(100, Sex.Male, false, false);
        initial.addAll(mice(100, Sex.Female, false, false));
        Simulation sim = run(population(initial), 14, 2);
        assertTrue(sim.isTruncated());
        assertTrue(sim.getFinalSize() <= Simulation.MAX_INDIVIDUALS);
    }

    @Test
    @DisplayName("Simular no cambia la poblacion registrada")
    void registeredPopulationNotChanged() {
        Population p = new Population("Pop", "Ana", 90);
        p.addMouse(new Mouse("M1", LocalDate.of(2025, 1, 1), 25, Sex.Male, 37f, "",
                new Chromosome(ChromosomeType.X, false), new Chromosome(ChromosomeType.Y, false)));
        p.addMouse(new Mouse("H1", LocalDate.of(2025, 1, 1), 25, Sex.Female, 37f, "",
                new Chromosome(ChromosomeType.X, false), new Chromosome(ChromosomeType.X, false)));
        assertTrue(run(p, 2, 1).getFinalSize() > 2);
        assertEquals(2, p.getNumMice());
    }

    @Test
    @DisplayName("Las repeticiones usan semillas consecutivas y se pueden reproducir")
    void repetitions() {
        DataPopulation data = new DataPopulation(40, 50, 10, 50, 10, 225);
        List<Simulation> a = Simulation.repeat(data, 3, 100);
        List<Simulation> b = Simulation.repeat(data, 3, 100);
        assertEquals(3, a.size());
        for (int i = 0; i < 3; i++) {
            assertEquals(a.get(i).getFinalSize(), b.get(i).getFinalSize());
            assertEquals(6, a.get(i).getCycles().size());     // 225 days = 5 cycles + cycle 0
        }
        // the repetition with seed 101 is the second one of a run that starts in 100
        assertEquals(a.get(1).getFinalSize(), Simulation.repeat(data, 1, 101).get(0).getFinalSize());
    }
}