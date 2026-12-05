package FileManager;
import LabMouses.*;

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
    }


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