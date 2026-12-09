package Simulation;

import LabMouses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * One repetition of the Monte Carlo simulation of a population.
 * All the random decisions use the same Random, received from outside, so
 * with the same seed the result is always the same. Use one object per
 * repetition. The simulation never reads or prints anything, so it can be
 * run from the tests without the menus.
 */
public class Simulation {


    /** Safety limit: maximum number of individuals in one repetition. */
    public static final int MAX_INDIVIDUALS = 20000;

    private final Random random;
    /** Counts at cycle 0 and at the end of each complete cycle. */
    private final List<CycleStats> cycles = new ArrayList<>();
    private boolean truncated = false;

    /** @param random random generator of this repetition (with a seed, the result can be repeated) */
    public Simulation(Random random) {
        this.random = random;
    }

    /**
     * Runs the simulation. The mice of the initial population are copied as
     * virtual mice (only sex and chromosomes), so the registered population
     * and its CSV are never changed. All of them are adults at the start.
     * Maturity is controlled with two lists: adults can reproduce; young were
     * born in the previous cycle and can't yet. At the end of each cycle the
     * young become adults and the newborns become the young, so a mouse born
     * in cycle k reproduces from cycle k + 2. If the population plus the new
     * litter would be more than MAX_INDIVIDUALS, the repetition stops without
     * adding the litter and it is marked as truncated.
     *
     * @param initial   registered or virtual population (it can be empty)
     * @param numCycles number of cycles of 45 days
     */
    public void run(Population initial, int numCycles) {
        cycles.clear();
        truncated = false;
        List<Mouse> adults = new ArrayList<>();
        for (Mouse m : initial.getMousePopulation()) {
            adults.add(new Mouse(m.getSex(), m.getCr1(), m.getCr2()));   // working copy
        }
        List<Mouse> young = new ArrayList<>();
        cycles.add(new CycleStats(0, adults, young));

        for (int cycle = 1; cycle <= numCycles; cycle++) {
            List<Mouse> newborns = new ArrayList<>();
            for (Family family : formFamilies(adults)) {
                newborns.addAll(family.listTheMouseReproduced(random));
            }
            if (adults.size() + young.size() + newborns.size() > MAX_INDIVIDUALS) {
                truncated = true;          // the litter of this cycle is not added
                break;
            }
            adults.addAll(young);          // born in the previous cycle: adults from the next one
            young = newborns;
            cycles.add(new CycleStats(cycle, adults, young));
        }
    }

    /**
     * Forms the families of a cycle: separates the adults into males, females
     * and fertile males (possible fathers for the females of a sterile male),
     * forms the groups and decides the kind of each family.
     */
    List<Family> formFamilies(List<Mouse> adults) {
        List<Mouse> males = new ArrayList<>();
        List<Mouse> females = new ArrayList<>();
        List<Mouse> fertileMales = new ArrayList<>();
        for (Mouse m : adults) {
            if (m.getSex() == Sex.Male) {
                males.add(m);
                if (!m.isSterile()) {
                    fertileMales.add(m);
                }
            } else {
                females.add(m);
            }
        }
        List<Family> families = new ArrayList<>();
        for (List<Mouse> group : formGroups(males, females)) {
            Mouse male = group.get(0);
            List<Mouse> groupFemales = group.subList(1, group.size());
            families.add(createFamily(male, groupFemales, fertileMales));
        }
        return families;
    }

    /**
     * While there is at least one free male and one free female: a random male
     * takes a random female. If the male is polygamous, a number 0-9 is drawn:
     * with less than 5 the family closes; otherwise another female joins (if
     * any is left) and it repeats. The chosen mice are removed from the lists
     * (without replacement), so a mouse is in one family at most.
     *
     * @return the groups: in each one, the male first and then his females
     */
    List<List<Mouse>> formGroups(List<Mouse> males, List<Mouse> females) {
        List<List<Mouse>> groups = new ArrayList<>();
        while (!males.isEmpty() && !females.isEmpty()) {
            List<Mouse> group = new ArrayList<>();
            Mouse male = takeRandom(males);
            group.add(male);
            group.add(takeRandom(females));
            if (male.isPolygamous()) {
                while (random.nextInt(10) >= 5 && !females.isEmpty()) {
                    group.add(takeRandom(females));
                }
            }
            groups.add(group);
        }
        return groups;
    }

    /**
     * Decides which kind of family a group is. The order matters: if all the
     * females are sterile, nobody reproduces whatever the male.
     */
    static Family createFamily(Mouse male, List<Mouse> females, List<Mouse> fertileMales) {
        boolean allSterile = true;
        for (Mouse female : females) {
            if (!female.isSterile()) {
                allSterile = false;
            }
        }
        if (allSterile) {
            return new FemaleSterilFamily(male, females);
        }
        if (male.isSterile()) {
            return new MaleSterilFamily(male, females, fertileMales);
        }
        if (females.size() >= 2) {
            return new PolygamousFamily(male, females);
        }
        return new RegularFamily(male, females.get(0));
    }

    /**
     * Removes a random mouse from the list and returns it. The last mouse is
     * moved to the free position (like the delete of the Entrega 1), so it is
     * O(1) and the order of the list doesn't matter.
     */
    private Mouse takeRandom(List<Mouse> list) {
        int i = random.nextInt(list.size());
        Mouse chosen = list.get(i);
        list.set(i, list.get(list.size() - 1));
        list.remove(list.size() - 1);
        return chosen;
    }

    /**
     * Repeats the simulation of the registered population. Repetition i
     * (0, 1, 2...) uses the seed firstSeed + i.
     *
     * @return a new list with one finished Simulation per repetition
     */
    public static List<Simulation> repeat(Population registered, int numCycles, int repetitions, long firstSeed) {
        List<Simulation> results = new ArrayList<>();
        for (int i = 0; i < repetitions; i++) {
            Simulation sim = new Simulation(new Random(firstSeed + i));
            sim.run(registered, numCycles);
            results.add(sim);
        }
        return results;
    }

    /**
     * Overload: repeats the simulation of a virtual population. Each repetition
     * creates its own initial population with its seed (firstSeed + i).
     *
     * @return a new list with one finished Simulation per repetition
     */
    public static List<Simulation> repeat(DataPopulation data, int repetitions, long firstSeed) {
        int numCycles = data.getDays() / Population.CYCLE_DAYS;
        List<Simulation> results = new ArrayList<>();
        for (int i = 0; i < repetitions; i++) {
            Random random = new Random(firstSeed + i);
            Simulation sim = new Simulation(random);
            sim.run(new Population(data, random), numCycles);
            results.add(sim);
        }
        return results;
    }

    public List<CycleStats> getCycles() { return cycles; }

    public boolean isTruncated() { return truncated; }


    /** @return number of individuals at the end of the last cycle calculated */
    public int getFinalSize() {
        return cycles.get(cycles.size() - 1).getTotal();
    }

    /**
     * Creates the litter of one female, used by the families: draws the number
     * of pups from the table of the family and creates each pup.
     *
     * @param sizes    possible number of pups
     * @param percents probability (%) of each size; they add up to 100
     * @return a new list with the pups
     */
    public static List<Mouse> litter(Mouse father, Mouse mother, int[] sizes, int[] percents, Random random) {
        List<Mouse> pups = new ArrayList<>(); // lista vacia para las crias
        int n = litterSize(sizes, percents, random); // sortean cuantas nacen
        for (int i = 0; i < n; i++) {
            pups.add(makePup(father, mother, random)); // crea cada cria y la añade
        }
        return pups;
    }


    /**
     * Draws a litter size: a number from 0 to 99 is chosen and the percentages
     * are added until the sum is bigger than the number, so each size comes
     * out with the probability of the table.
     */
    public static int litterSize(int[] sizes, int[] percents, Random random) {
        int r = random.nextInt(100);
        int accumulated = 0;
        for (int i = 0; i < sizes.length; i++) {
            accumulated += percents[i];
            if (r < accumulated) {
                return sizes[i];
            }
        }
        return sizes[sizes.length - 1];
    }

    /**
     * Creates a pup. 50 % the X or the Y of the father, 50 % one of the two X
     * of the mother. If the father gives his X it is a female (XX); if he gives
     * his Y, a male (XY). The chromosomes keep their mutations.
     */
    public static Mouse makePup(Mouse father, Mouse mother, Random random) {
        // 50 %: the father gives his X (cr1) or his Y (cr2)
        Chromosome fromFather;
        if (random.nextBoolean()) {
            fromFather = father.getCr1();
        } else {
            fromFather = father.getCr2();
        }

        // 50 %: the mother gives one of her two X
        Chromosome fromMother;
        if (random.nextBoolean()) {
            fromMother = mother.getCr1();
        } else {
            fromMother = mother.getCr2();
        }

        // X from the father -> female (XX); Y from the father -> male (XY)
        Sex sex;
        if (fromFather.getType() == ChromosomeType.X) {
            sex = Sex.Female;
        } else {
            sex = Sex.Male;
        }

        // cr1 is always the X of the mother; cr2 is the one of the father (X or Y)
        return new Mouse(sex, fromMother, fromFather);
    }
}