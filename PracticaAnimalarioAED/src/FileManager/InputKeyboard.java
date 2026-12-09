package FileManager;
import LabMouses.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Reads data from the keyboard and builds the objects of the model with it.
 * If the user writes something with a wrong format (a word instead of a
 * number, a wrong date...), the question is repeated. The rules of the
 * model (temperature range, unique code...) are checked by the constructors
 * of Mouse and Population.
 */
public class InputKeyboard {

    /** Only one Scanner for the whole program. It is not closed: it would close System.in. */
    private static final Scanner input = new Scanner(System.in);

    /** Shows a message and reads a whole line. */
    public static String readText(String message) {
        System.out.print(message);
        return input.nextLine();
    }

    /** Reads an integer. It asks again until the text is a valid integer. */
    public static int readInt(String message) {
        while (true) {
            String text = readText(message);
            try {
                return Integer.parseInt(text.trim());
            } catch (NumberFormatException e) {
                System.out.println("\"" + text + "\" is not an integer, try again.");
            }
        }
    }

    /** Reads a decimal number */
    public static float readFloat(String message) {
        while (true) {
            String text = readText(message);
            try {
                return Float.parseFloat(text.trim());
            } catch (NumberFormatException e) {
                System.out.println("\"" + text + "\" is not a number, try again (use a dot: 37.5).");
            }
        }
    }

    /** Reads a date with format YYYY-MM-DD. */
    public static LocalDate readDate(String message) {
        while (true) {
            String text = readText(message);
            try {
                return LocalDate.parse(text.trim());
            } catch (DateTimeParseException e) {
                System.out.println("\"" + text + "\" is not a valid date, try again (YYYY-MM-DD).");
            }
        }
    }
    /** Reads y or n. Anything else is asked again. */
    public static boolean readYesNo(String message) {
        while (true) {
            String text = readText(message).trim();
            if (text.equalsIgnoreCase("y")) {
                return true;
            }
            if (text.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Answer y or n.");
        }
    }

    /** Reads M (male) or F (female). Anything else is asked again. */
    public static Sex readSex(String message) {
        while (true) {
            String text = readText(message).trim();
            if (text.equalsIgnoreCase("M")) {
                return Sex.Male;
            }
            if (text.equalsIgnoreCase("F")) {
                return Sex.Female;
            }
            System.out.println("Answer M or F.");
        }
    }
    /**
     * Asks if a chromosome is mutated and creates it. The type is not asked:
     * it depends on the sex, so it is decided by the program and the user
     * can't create an impossible configuration.
     *
     * @param type type of the chromosome (X or Y)
     * @param name name shown in the question, e.g. "first X"
     */
    public static Chromosome getChromosome(ChromosomeType type, String name) {
        boolean mutated = readYesNo("Is the " + name + " chromosome mutated? (y/n): ");
        return new Chromosome(type, mutated);
    }

    /**
     * Used when a file of the Entrega 1 has days that are not valid any more.
     * Asks for new days until they are valid, or 0 to cancel.
     *
     * @param oldDays days written in the file
     * @return the new days (multiple of 45 between 45 and 630), or 0 if the user cancels
     */
    public static int readNewDays(int oldDays) {
        System.out.println("The file has " + oldDays + " days in the lab, which is not valid any more.");
        while (true) {
            int days = readInt("New days (multiple of " + Population.CYCLE_DAYS + ", " + Population.MIN_DAYS
                    + "-" + Population.MAX_DAYS + ") or 0 to cancel the load: ");
            if (days == 0 || Population.isValidDays(days)) {
                return days;
            }
            System.out.println(days + " is not a valid number of days.");
        }
    }

    /** Asks how to sort the list of mice. Anything else than 1, 2 or 3 is asked again. */
    public static SortCriterion readSortCriterion() {
        System.out.println("Sort by: 1. Reference   2. Birth date (oldest first)   3. Weight (heaviest first)");
        while (true) {
            int option = readInt("Choose a criterion: ");
            if (option == 1) {
                return SortCriterion.REFERENCE;
            } else if (option == 2) {
                return SortCriterion.BIRTH_DATE;
            } else if (option == 3) {
                return SortCriterion.WEIGHT;
            } else {
                System.out.println("Answer 1, 2 or 3.");
            }
        }
    }

    /**
     * Asks for the values of a virtual population (NR, M, ME, MP, HE, days).
     *
     * @throws IllegalArgumentException if a value is out of its range
     */
    public static DataPopulation getDataPopulationFromKeyboard() {
        int nr = readInt("NR, initial number of mice (1-" + DataPopulation.MAX_INITIAL_MICE + "): ");
        int m = readInt("M, % of males (0-100): ");
        int me = readInt("ME, % of males with the sterility mutation in X (0-100): ");
        int mp = readInt("MP, % of males with the polygamy mutation in Y (0-100): ");
        int he = readInt("HE, % for each X of a female to have the sterility mutation (0-100): ");
        int days = readInt("Days to simulate (multiple of " + Population.CYCLE_DAYS + ", "
                + Population.MIN_DAYS + "-" + Population.MAX_DAYS + "): ");
        return new DataPopulation(nr, m, me, mp, he, days);
    }

    /**
     * Asks for the data of a mouse and creates it.
     *
     * @throws IllegalArgumentException if a value is not valid for Mouse
     */
    public static Mouse getMouseFromKeyboard() {
        String id = readText("Reference code: ");
        LocalDate birthDate = readDate("Birth date (YYYY-MM-DD): ");
        int weight = readInt("Weight (g): ");
        float temperature = readFloat("Temperature (ºC): ");
        String observations = readText("Observations: ");
        Sex sex = readSex("Sex (M/F): ");

        Chromosome cr1 = getChromosome(ChromosomeType.X, "first X");
        Chromosome cr2;
        if (sex == Sex.Male) {
            cr2 = getChromosome(ChromosomeType.Y, "Y");
        } else {
            cr2 = getChromosome(ChromosomeType.X, "second X");
        }
        return new Mouse(id, birthDate, weight, sex, temperature, observations, cr1, cr2);
    }

    /**
     * Asks for the data of a new population (without mice) and creates it.
     *
     * @throws IllegalArgumentException if a value is not valid for Population
     */
    public static Population getPopulationFromKeyboard() {
        String name = readText("Name: ");
        String responsible = readText("Person in charge: ");
        int days = readInt("Days in the lab (multiple of " + Population.CYCLE_DAYS + ", "
                + Population.MIN_DAYS + "-" + Population.MAX_DAYS + "): ");
        return new Population(name, responsible, days);
    }
}