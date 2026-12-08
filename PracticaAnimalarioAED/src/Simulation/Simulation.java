package Simulation;

import LabMouses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Simulation {


    public static final int MAX_INDIVIDUALS = 20000;

    private final Random random;
    private final List<CycleStats> cycles = new ArrayList<>();
    private boolean truncated = false;

    public Simulation(Random random) {
        this.random = random;
    }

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

    private Mouse takeRandom(List<Mouse> list) {
        int i = random.nextInt(list.size());
        Mouse chosen = list.get(i);
        list.set(i, list.get(list.size() - 1));
        list.remove(list.size() - 1);
        return chosen;
    }

    public static List<Simulation> repeat(Population registered, int numCycles, int repetitions, long firstSeed) {
        List<Simulation> results = new ArrayList<>();
        for (int i = 0; i < repetitions; i++) {
            Simulation sim = new Simulation(new Random(firstSeed + i));
            sim.run(registered, numCycles);
            results.add(sim);
        }
        return results;
    }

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


    public int getFinalSize() {
        return cycles.get(cycles.size() - 1).getTotal();
    }

    public static List<Mouse> litter(Mouse father, Mouse mother, int[] sizes, int[] percents, Random random) {
        List<Mouse> pups = new ArrayList<>(); // lista vacia para las crias
        int n = litterSize(sizes, percents, random); // sortean cuantas nacen
        for (int i = 0; i < n; i++) {
            pups.add(makePup(father, mother, random)); // crea cada cria y la añade
        }
        return pups;
    }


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