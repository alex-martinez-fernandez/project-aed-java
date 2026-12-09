package LabMouses;

import FileManager.*;
import Simulation.*;

import java.io.File;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.List;


/**
 * Entry point of the program. It shows the menu in a loop, keeps the state
 * of the program (active population, its file, the unsaved changes and the
 * last virtual population) and runs the option chosen by the user.
 * It never reads the keyboard or prints directly: it uses InputKeyboard and
 * OutputKeyboard.
 */
public class Main {

    /** Active registered population, or {@code null} if there is none. */
    private static Population population = null;

    private static File currentFile = null; // fichero asociado a poblacion activa ( donde se guardo o abrio por ultima vez)

    /** Values of the last virtual population configured (option 11), or {@code null}. Not saved in the CSV. */
    private static DataPopulation dataPopulation = null;

    /** {@code true} when the active population has changes that are not saved in its file. */
    private static boolean modified = false;


    /**
     * Shows the main menu until the user chooses 0. Before exiting, it asks
     * for confirmation if there are unsaved changes.
     */
    public static void main(String[] args) {
        int option;
        do {
            if (currentFile == null) {
                OutputKeyboard.showMainMenu(population, null);
            } else {
                OutputKeyboard.showMainMenu(population, currentFile.getName());
            }
            option = InputKeyboard.readInt("Choose an option: ");
            switch (option) {
                case 0 -> {
                    if (!confirmDiscardChanges()) {
                        option = -1;
                    } else {
                        OutputKeyboard.showMessage("Goodbye!");
                    }
                }
                case 1 -> openPopulation();
                case 2 -> createPopulation();
                case 3 -> addMouse();
                case 4 -> listMice();
                case 5 -> deleteMouse();
                case 6 -> modifyMouse();
                case 7 -> showMouse();
                case 8 -> save();
                case 9 -> saveAs();
                case 10 -> modifyPopulation();
                case 11 -> configureVirtualPopulation();
                case 12 -> simulate();
                default -> OutputKeyboard.showMessage("Invalid option.");
            }
        } while (option != 0);
    }
    /**
     * Option 1: loads a population from a CSV file. If the file has days of
     * the Entrega 1 that are not valid now, it asks for new days first (0
     * cancels the load). The active population is only replaced if the whole
     * file is correct, so a failed or cancelled load never changes it.
     */
    private static void openPopulation() {
        if (!confirmDiscardChanges()) return;
        String path = InputKeyboard.readText("File to open: ").trim();
        if (path.isEmpty()) {
            OutputKeyboard.showMessage("No file given.");
            return;
        }
        File file = new File(path);
        try {
            // un fichero de la primera entrega puede tener dias invalidos
            // despues los dias son pedidos
            int newDays = 0;                                   // 0: guardamos los dias del fichero
            int fileDays = InputFile.readDays(file);
            if (InputFile.isOldDays(fileDays)) {
                newDays = InputKeyboard.readNewDays(fileDays);
                if (newDays == 0) {
                    OutputKeyboard.showMessage("Load cancelled. The active population has not changed.");
                    return;
                }
            }
            Population loaded = InputFile.getPopulationFromFile(file, newDays);
            //Estas lineas solo se ejecutan si getPopulationFromFile ha terminado sin errores.
            population = loaded;
            currentFile = file;
            // con los nuevos dias el fichero es diferente a alterior hasta que el usuario lo guarde
            modified = (newDays != 0);
            OutputKeyboard.showMessage("Population " + population.getName() + " loaded: "
                    + population.getNumMice() + " mice.");
        } catch (FileNotFoundException e) {     // priero la excepcion hija y despues la del padre
            OutputKeyboard.showMessage("The file " + file.getAbsolutePath() + " doesn't exist or can't be opened.");
        } catch (IOException e) {
            OutputKeyboard.showMessage("Error reading the file: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            OutputKeyboard.showMessage("The file has a wrong format. " + e.getMessage());
        }
    }


    /**
     * Option 2: asks for the data of a new empty population, which becomes the
     * active one. It has no file yet.
     */
    private static void createPopulation() {
        if (!confirmDiscardChanges()) return;
        try {
            population = InputKeyboard.getPopulationFromKeyboard();
            currentFile = null;         // a new population is not saved in any file yet
            modified = true;
            OutputKeyboard.showMessage("Population created.");
        } catch (IllegalArgumentException e) {
            OutputKeyboard.showMessage("Error: " + e.getMessage());
        }
    }
    /**
     * Asks for the data and mutations of a mouse and adds it to the active
     * population. If any value is invalid or the reference is already used,
     * the mouse is not added.
     */
    private static void addMouse() {
        if (!checkPopulation(false)) return;
        try {
            Mouse mouse = InputKeyboard.getMouseFromKeyboard();
            population.addMouse(mouse);
            modified = true;
            OutputKeyboard.showMessage("Mouse " + mouse.getMouseId() + " added.");
        } catch (IllegalArgumentException e) {
            OutputKeyboard.showMessage("Mouse not added: " + e.getMessage());
        }
    }
    /**
     * Option 4: asks for the sort criterion and shows the mice sorted.
     * The population itself is not changed.
     */
    private static void listMice() {
        if (!checkPopulation(true)) return;      // true: it needs at least one mouse
        SortCriterion criterion = InputKeyboard.readSortCriterion();
        OutputKeyboard.showSortedMice(population.getMiceSortedBy(criterion), criterion);
    }
    //Error te cargas el encapsulamiento con public
    /**
     * Option 5: asks for a reference code and removes that mouse. If there is
     * no mouse with that code, nothing changes.
     */
    private static void deleteMouse() {
        if (!checkPopulation(true)) return;
        String id = InputKeyboard.readText("Reference code of the mouse to delete: ").trim();
        try {
            population.deleteMouse(id);
            modified = true;
            OutputKeyboard.showMessage("Mouse " + id + " deleted.");
        } catch (IllegalArgumentException e) {
            // deleteMouse throws it when the id doesn't exist: nothing is changed
            OutputKeyboard.showMessage("There is no mouse with the reference " + id + ".");
        }
    }

    /**
     * Asks for a reference code and opens a submenu to modify the data of that
     * mouse: reference code, weight, temperature, observations, birth date, or
     * sex and chromosomes. The submenu is shown until the user chooses 0.
     * Every new value is validated before changing the mouse, so an invalid
     * change is rejected and the mouse keeps its previous data. When the sex
     * changes, the chromosomes are asked again so they match the new sex.
     */
    private static void modifyMouse() {
        if (!checkPopulation(true)) return;
        String id = InputKeyboard.readText("Reference code of the mouse to modify: ").trim();
        Mouse mouse;
        try {
            mouse = population.getMouse(id);
        } catch (IllegalArgumentException e) {
            OutputKeyboard.showMessage("There is no mouse with the reference " + id + ".");
            return;
        }

        int option;
        do {
            OutputKeyboard.showModifyMenu(mouse);
            option = InputKeyboard.readInt("Choose an option: ");

            try {
                switch (option) {
                    case 0 -> OutputKeyboard.showMessage("Back to the main menu.");
                    case 1 -> {
                        String newId = InputKeyboard.readText("New reference code: ").trim();
                        population.changeMouseId(mouse.getMouseId(), newId);
                        OutputKeyboard.showMessage("Reference changed.");
                    }
                    case 2 -> {
                        mouse.setWeight(InputKeyboard.readInt("New weight (g): "));
                        OutputKeyboard.showMessage("Weight changed.");
                    }
                    case 3 -> {
                        mouse.setTemperature(InputKeyboard.readFloat("New temperature (ºC): "));
                        OutputKeyboard.showMessage("Temperature changed.");
                    }
                    case 4 -> {
                        mouse.setObservations(InputKeyboard.readText("New observations: "));
                        OutputKeyboard.showMessage("Observations changed.");
                    }
                    case 5 -> {
                        // birthDate is final: a new mouse is created with the new date
                        LocalDate newDate = InputKeyboard.readDate("New birth date (YYYY-MM-DD): ");
                        Mouse newMouse = new Mouse(mouse.getMouseId(), newDate, mouse.getWeight(),
                                mouse.getSex(), mouse.getTemperature(), mouse.getObservations(),
                                mouse.getCr1(), mouse.getCr2());
                        mouse = replaceMouse(mouse, newMouse);
                        OutputKeyboard.showMessage("Birth date changed.");
                    }
                    case 6 -> {
                        // sex and chromosomes are final: a new mouse is created.
                        // The chromosomes are asked again so they match the new sex (XY or XX).
                        Sex newSex = InputKeyboard.readSex("New sex (M/F): ");
                        Chromosome cr1 = InputKeyboard.getChromosome(ChromosomeType.X, "first X");
                        Chromosome cr2;
                        if (newSex == Sex.Male) {
                            cr2 = InputKeyboard.getChromosome(ChromosomeType.Y, "Y");
                        } else {
                            cr2 = InputKeyboard.getChromosome(ChromosomeType.X, "second X");
                        }
                        Mouse newMouse = new Mouse(mouse.getMouseId(), mouse.getBirthDate(), mouse.getWeight(),
                                newSex, mouse.getTemperature(), mouse.getObservations(), cr1, cr2);
                        mouse = replaceMouse(mouse, newMouse);
                        OutputKeyboard.showMessage("Sex and chromosomes changed.");
                    }
                    default -> OutputKeyboard.showMessage("Invalid option.");
                }
                if (option >= 1 && option <= 6) {
                    modified = true;
                }
            } catch (IllegalArgumentException e) {
                //Capturar Exception es mala practica ya que en las validaciones anidadas se pregunta por otras mas especificas
                OutputKeyboard.showMessage("Change rejected: " + e.getMessage());
            }
        } while (option != 0);
    }

    /**
     * Opens a submenu to change the name, the person in charge or the days in
     * the lab of the active population. A wrong value is rejected by the
     * setters of Population and nothing is changed.
     */
    private static void modifyPopulation() {
        if (!checkPopulation(false)) return;
        int option;
        do {
            OutputKeyboard.showModifyPopulationMenu(population);
            option = InputKeyboard.readInt("Choose an option: ");
            try {
                switch (option) {
                    case 0 -> OutputKeyboard.showMessage("Back to the main menu.");
                    case 1 -> population.setName(InputKeyboard.readText("New name: "));
                    case 2 -> population.setResponsible(InputKeyboard.readText("New person in charge: "));
                    case 3 -> population.setDaysInLab(InputKeyboard.readInt("New days in the lab (multiple of "
                            + Population.CYCLE_DAYS + ", " + Population.MIN_DAYS + "-" + Population.MAX_DAYS + "): "));
                    default -> OutputKeyboard.showMessage("Invalid option.");
                }
                if (option >= 1 && option <= 3) {
                    modified = true;
                    OutputKeyboard.showMessage("Population changed.");
                }
            } catch (IllegalArgumentException e) {
                OutputKeyboard.showMessage("Change rejected: " + e.getMessage());
            }
        } while (option != 0);
    }

    /**
     * Option 11: asks for the values of a virtual population. If they are
     * valid they replace the previous ones; if not, the previous ones are kept.
     */
    private static void configureVirtualPopulation() {
        try {
            dataPopulation = InputKeyboard.getDataPopulationFromKeyboard();
            OutputKeyboard.showMessage("Virtual population configured: " + dataPopulation);
        } catch (IllegalArgumentException e) {
            OutputKeyboard.showMessage("Virtual population not changed: " + e.getMessage());
        }
    }
    /**
     * Replaces a mouse of the active population with a new version of it.
     * It is used to change final attributes (birth date, sex and chromosomes),
     * which can't be changed in the existing object. The new mouse must be
     * created (and therefore validated) before calling this method, so the
     * old mouse is only deleted when the new one is valid.
     *
     * @param oldMouse mouse currently stored in the population
     * @param newMouse new version of the mouse, with the same reference code
     * @return the new mouse, so it can keep being modified
     */
    private static Mouse replaceMouse(Mouse oldMouse, Mouse newMouse) {
        population.deleteMouse(oldMouse.getMouseId());
        population.addMouse(newMouse);
        return newMouse;
    }

    /** Option 7: asks for a reference code and shows all the data of that mouse. */
    private static void showMouse() {
        if (!checkPopulation(true)) return;
        String id = InputKeyboard.readText("Reference code: ").trim();
        try {
            OutputKeyboard.showMouse(population.getMouse(id));
        } catch (IllegalArgumentException e) {
            // getMouse throws it when the id doesn't exist
            OutputKeyboard.showMessage("There is no mouse with the reference " + id + ".");
        }
    }

    /**
     * Option 12: runs the simulation from the registered population or from
     * the virtual population, with the number of repetitions and the first
     * seed given by the user, and shows the results. The simulation works with
     * copies, so the registered population and its file are never changed.
     */
    private static void simulate() {
        int source = InputKeyboard.readInt("Simulate: 1. Registered population   2. Virtual population: ");
        if (source == 1 && !checkPopulation(false)) {
            return;
        }
        if (source == 2 && dataPopulation == null) {
            OutputKeyboard.showMessage("There is no virtual population. Configure it first (option 11).");
            return;
        }
        if (source != 1 && source != 2) {
            OutputKeyboard.showMessage("Invalid option.");
            return;
        }
        int repetitions = InputKeyboard.readInt("Number of repetitions (1-100): ");
        if (repetitions < 1 || repetitions > 100) {
            OutputKeyboard.showMessage("The number of repetitions must be between 1 and 100.");
            return;
        }
        long seed = InputKeyboard.readInt("Seed of the first repetition (an integer): ");

        List<Simulation> results;
        if (source == 1) {
            int cycles = population.getDaysInLab() / Population.CYCLE_DAYS;
            results = Simulation.repeat(population, cycles, repetitions, seed);
        } else {
            results = Simulation.repeat(dataPopulation, repetitions, seed);
        }
        OutputKeyboard.showSimulation(results, seed);
    }

    /**
     * Saves the active population in the file it was opened from or last saved
     * to. If it has never been saved, it works as "Save as".
     */
    private static void save() {
        if (!checkPopulation(false)) return;
        if (currentFile == null) {
            saveAs();
            return;
        }
        writeTo(currentFile);
    }

    /**
     * Asks for a file and saves the active population in it. If the file
     * already exists, it asks before overwriting it. From then on, "Save"
     * uses this new file.
     */
    private static void saveAs() {
        if (!checkPopulation(false)) return;
        String path = InputKeyboard.readText("Save as (file name, e.g. population.csv): ").trim();
        if (path.isEmpty()) {
            OutputKeyboard.showMessage("No file given. Nothing saved.");
            return;
        }
        File file = new File(path); // Crea el objeto File con esa ruta pero no hay nada en el disco aun.
        if (file.isDirectory()) {
            OutputKeyboard.showMessage(file.getAbsolutePath() + " is a folder, not a file.");
            return;
        }
        if (file.exists() && !file.equals(currentFile)
                && !InputKeyboard.readYesNo("The file already exists. Overwrite it? (y/n): ")) {
            OutputKeyboard.showMessage("Nothing saved.");
            return;
        }
        if (writeTo(file)) {
            currentFile = file;
        }
    }

    /**
     * Writes the active population in the file and tells the user the result.
     * Shared by save() and saveAs(), which only differ in how they choose the file.
     *
     * @return {@code true} if the population was saved
     */
    private static boolean writeTo(File file) {
        try {
            OutputFile.savePopulationInFile(population, file);
            OutputKeyboard.showMessage("Population saved in " + file.getAbsolutePath());
            modified = false;
            return true;
        } catch (IOException e) {
            // e.g. the folder doesn't exist or there are no permissions
            OutputKeyboard.showMessage("The population could not be saved: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            OutputKeyboard.showMessage("The population could not be saved. " + e.getMessage());
        }
        return false;
    }
    /**
     * If the active population has unsaved changes, warns the user and asks
     * if they want to continue anyway (and lose the changes).
     *
     * @return {@code true} if there are no unsaved changes or the user accepts losing them
     */
    private static boolean confirmDiscardChanges() {
        if (population == null || !modified) {
            return true;
        }
        return InputKeyboard.readYesNo("The population has unsaved changes. Continue and lose them? (y/n): ");
    }

    /**
     * Checks that there is an active population (and, if asked, that it has
     * mice) and tells the user if not. It replaces the same checks that were
     * repeated at the beginning of almost every option.
     *
     * @param needsMice {@code true} if the option needs at least one mouse
     * @return {@code true} if the option can go on
     */
    private static boolean checkPopulation(boolean needsMice) {
        if (population == null) {
            OutputKeyboard.showMessage("There is no active population.");
            return false;
        }
        if (needsMice && population.getNumMice() == 0) {
            OutputKeyboard.showMessage("The population has no mice.");
            return false;
        }
        return true;
    }
}