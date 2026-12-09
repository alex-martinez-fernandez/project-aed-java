package FileManager;
import LabMouses.*;
import Simulation.*;

import java.util.List;



/**
 * Shows information on the screen: menus, mice and messages.
 * All the System.out of the user interface is here, so the main only
 * decides what to do and the model classes don't print anything.
 */
public class OutputKeyboard {

    /**
     * Shows the main menu and the state of the program.
     *
     * @param population active population, or null if there is none
     * @param fileName   name of the file of the population, or null if it has never been saved
     */
    public static void showMainMenu(Population population, String fileName) {
        System.out.println();
        System.out.println("LAB MOUSES MENU");
        if (population == null) {
            System.out.println("No active population");
        } else {
            System.out.print("Active population: " + population.getName()
                    + ", " + population.getNumMice() + " mice");
            if (fileName == null) {
                System.out.println(" (not saved yet)");
            } else {
                System.out.println(" (file: " + fileName + ")");
            }
        }
        System.out.println("0. Exit");
        System.out.println("1. Open population");
        System.out.println("2. Create population");
        System.out.println("3. Add mouse");
        System.out.println("4. List mice");
        System.out.println("5. Delete mouse");
        System.out.println("6. Modify mouse");
        System.out.println("7. Show mouse");
        System.out.println("8. Save");
        System.out.println("9. Save as");
        System.out.println("10. Modify population data");
        System.out.println("11. Configure virtual population");
        System.out.println("12. Run Simulation");
    }


    /** Shows the submenu to modify the name, the person in charge and the days of the population. */
    public static void showModifyPopulationMenu(Population population) {
        System.out.println();
        System.out.println("Modifying population " + population.getName()
                + " (person in charge: " + population.getResponsible()
                + ", days: " + population.getDaysInLab() + ")");
        System.out.println("1. Name");
        System.out.println("2. Person in charge");
        System.out.println("3. Days in the lab");
        System.out.println("0. Back");
    }


    /** Shows the submenu to modify a mouse. */
    public static void showModifyMenu(Mouse mouse) {
        System.out.println();
        System.out.println("Modifying " + mouse);
        System.out.println("1. Reference code");
        System.out.println("2. Weight");
        System.out.println("3. Temperature");
        System.out.println("4. Observations");
        System.out.println("5. Birth date");
        System.out.println("6. Sex and chromosomes");
        System.out.println("0. Back");
    }

    /** Shows the reference codes, one per line. */
    public static void showIds(String[] ids) {
        if (ids.length == 0) {
            System.out.println("The population has no mice.");
        }
        for (String id : ids) {
            System.out.println(" - " + id);
        }
    }

    /** Shows all the data of a mouse, with its mutations, sterility and polygamy. */
    public static void showMouse(Mouse m) {
        System.out.println("Reference:    " + m.getMouseId());
        System.out.println("Birth date:   " + m.getBirthDate());
        System.out.println("Weight:       " + m.getWeight() + " g");
        System.out.println("Sex:          " + m.getSex());
        System.out.println("Temperature:  " + m.getTemperature() + " ºC");
        System.out.println("Observations: " + m.getObservations());
        System.out.println("Chromosome 1: " + m.getCr1().getType() + " mutated: " + yesNo(m.getCr1().isMutated()));
        System.out.println("Chromosome 2: " + m.getCr2().getType() + " mutated: " + yesNo(m.getCr2().isMutated()));
        System.out.println("Sterile:      " + yesNo(m.isSterile()));
        System.out.println("Polygamous:   " + yesNo(m.isPolygamous()));
    }

    /**
     * Shows the result of a simulation: the seeds used, the table of the first
     * repetition cycle by cycle (columns separated with tabs), the final size
     * of each repetition, and the average, minimum and maximum of the
     * repetitions that were not truncated.
     *
     * @param results   one finished Simulation per repetition, in order
     * @param firstSeed seed of the first repetition (repetition i uses firstSeed + i)
     */
    public static void showSimulation(List<Simulation> results, long firstSeed) {
        System.out.println();
        System.out.println("Seeds used: " + firstSeed + " to " + (firstSeed + results.size() - 1)
                + " (one per repetition, consecutive)");

        //repeticiones
        Simulation first = results.get(0);
        System.out.println();
        System.out.println("Repetition 1 (seed " + firstSeed + ")");
        System.out.println("Cycle\tTotal\tMales\t\tFemales\t\tM sterile\tM polygamous\tM fertile"
                + "\tF no mutation\tF one X\t\tF two X");
        for (CycleStats c : first.getCycles()) {
            String line = c.getCycle() + "\t" + c.getTotal()
                    + "\t" + cell(c.getMales(), c.getTotal())
                    + "\t" + cell(c.getFemales(), c.getTotal())
                    + "\t" + cell(c.getMalesSterile(), c.getMales())
                    + "\t" + cell(c.getMalesPolygamous(), c.getMales())
                    + "\t" + cell(c.getMalesNormal(), c.getMales())
                    + "\t" + cell(c.getFemalesNoMutation(), c.getFemales())
                    + "\t" + cell(c.getFemalesOneMutation(), c.getFemales())
                    + "\t" + cell(c.getFemalesSterile(), c.getFemales());
            if (c.getMales() == 0) {
                line += "  (no males)";
            }
            if (c.getFemales() == 0) {
                line += "  (no females)";
            }
            System.out.println(line);
        }
        if (first.isTruncated()) {
            System.out.println("Truncated by the safety limit of " + Simulation.MAX_INDIVIDUALS + " individuals.");
        }

        int completed = 0;
        int truncated = 0;
        long sum = 0;
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        System.out.println();
        for (int i = 0; i < results.size(); i++) {
            Simulation r = results.get(i);
            String line = "Repetition " + (i + 1) + " (seed " + (firstSeed + i) + "): final size " + r.getFinalSize();
            if (r.isTruncated()) {
                line += " - TRUNCATED";
                truncated++;
            } else {
                completed++;
                sum += r.getFinalSize();
                min = Math.min(min, r.getFinalSize());
                max = Math.max(max, r.getFinalSize());
            }
            System.out.println(line);
        }
        System.out.println();
        System.out.println("Completed repetitions: " + completed + ", truncated: " + truncated);
        if (completed == 0) {
            System.out.println("No repetition finished: a complete final summary can't be given.");
        } else {
            double average = (double) sum / completed;
            System.out.println("Final population of the completed repetitions: average " + oneDecimal(average)
                    + ", minimum " + min + ", maximum " + max);
        }
    }

    /** "n (p%)": a number and its percentage over whole. */
    private static String cell(int n, int whole) {
        return n + " (" + oneDecimal(CycleStats.percent(n, whole)) + "%)";
    }

    /** Rounds a number to one decimal: 56.4387 -> 56.4 */
    private static double oneDecimal(double value) {
        return Math.round(value * 10) / 10.0;
    }


    /**
     * Shows the mice in the order of the list: the code and, when the list is
     * sorted by birth date or weight, the value used to sort.
     */
    public static void showSortedMice(List<Mouse> mice, SortCriterion criterion) {
        for (Mouse m : mice) {
            if (criterion == SortCriterion.BIRTH_DATE) {
                System.out.println(" - " + m.getMouseId() + "  (born " + m.getBirthDate() + ")");
            } else if (criterion == SortCriterion.WEIGHT) {
                System.out.println(" - " + m.getMouseId() + "  (" + m.getWeight() + " g)");
            } else {
                System.out.println(" - " + m.getMouseId());
            }
        }
    }

    /** Shows a message. */
    public static void showMessage(String message) {
        System.out.println(message);
    }

    private static String yesNo(boolean value) {
        if (value) {
            return "yes";
        }
        return "no";
    }
}