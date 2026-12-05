package LabMouses;

/**
 * Population of laboratory mice, identified by a name, a person in charge and
 * the number of days it has spent in the lab.
 * Mice are stored in a fixed-size array that can hold up to {@link #MAX_MOUSES} mice.
 */
public class Population {


    public static final int CYCLE_DAYS = 45;
    public static final int MIN_DAYS = CYCLE_DAYS;        // 1 cycle
    public static final int MAX_DAYS = 14 * CYCLE_DAYS;   // 14 cycles = 630 days
    public static final int MAX_MOUSES = 10000;

    private String name;
    private String responsible;
    private int daysInLab;
    /**
     * Private so the array can only be changed through the methods of this
     * class, which keep the population coherent: no null or repeated mice,
     * at most {@link #MAX_MOUSES}, and {@code numMouses} always matching the
     * mice stored.
     */

    private Mouse[] mice = new Mouse[MAX_MOUSES];
    private int numMouses = 0; //not static: each population counts its own mouse


    /**
     * Creates an empty population.
     *
     * @param name        name of the population; must not be {@code null} or blank
     * @param responsible person in charge; must not be {@code null} or blank
     * @param daysInLab   days in the lab, between {@link #MIN_DAYS} and {@link #MAX_DAYS}
     * @throws IllegalArgumentException if any of the values is not valid
     */

    public Population(String name, String responsible, int daysInLab) {
        validateText(name, "The name of the population should be set.");
        validateText(responsible, "The  responsible of the population should be set.");
        validateDays(daysInLab);
        this.name = name.trim();
        this.responsible = responsible.trim();
        this.daysInLab = daysInLab;
    }

    /**
     * Adds a mouse at the first free position of the population.
     *
     * @param mouse mouse to add; must not be {@code null}
     * @throws IllegalArgumentException       if the mouse is {@code null} or there is
     *                                        already a mouse with the same reference code
     * @throws ArrayIndexOutOfBoundsException if the population already holds
     *                                        {@link #MAX_MOUSES} mice
     */
    public void addMouse(Mouse mouse) {
        if (mouse == null) {
            throw new IllegalArgumentException("The mouse can't be null");
        }
        if (numMouses == MAX_MOUSES) {
            throw new ArrayIndexOutOfBoundsException("The maximum number of mouse in the lab is " + MAX_MOUSES +
                    "you've surpassed the limit");
        }
        if (findMouse(mouse.getMouseId()) != -1) {
            throw new IllegalArgumentException("The mouse with this id is already present in the lab");
        }
        mice[numMouses] = mouse;
        numMouses++;
    }

    /**
     * Removes a mouse from the population. The last mouse of the array is moved
     * to the freed position, so the order of the mice may change.
     *
     * @param mouseId reference code of the mouse to remove
     * @throws IllegalArgumentException if there is no mouse with that reference code
     */
    public void deleteMouse(String mouseId) {
        int pos = findMouse(mouseId);
        if (pos == -1) {
            throw new IllegalArgumentException("There is no mouses with this id in the lab");
        }
        mice[pos] = mice[numMouses - 1];
        mice[numMouses - 1] = null;
        numMouses--;
    }

    /**
     * Returns the mouse with the given reference code.
     *
     * @param mouseId reference code of the mouse
     * @return the mouse with that reference code
     * @throws IllegalArgumentException if there is no mouse with that reference code
     */
    Mouse getMouse(String mouseId) {
        int pos = findMouse(mouseId);
        if (pos == -1) {
            throw new IllegalArgumentException("There is no mouses with this id in the lab");
        }
        return mice[pos];
    }

    /**
     * Changes the reference code of a mouse of the population, checking that
     * the new code is not used by another mouse. Changing it to the same code
     * it already has is allowed.
     *
     * @param oldId current reference code of the mouse
     * @param newId new reference code; must not be {@code null} or blank
     * @throws IllegalArgumentException if there is no mouse with {@code oldId},
     *                                  if another mouse already uses {@code newId},
     *                                  or if {@code newId} is {@code null} or blank
     */
    public void changeMouseId(String oldId, String newId) {
        Mouse mouse = getMouse(oldId);
        if (newId != null && findMouse(newId) != -1 && !newId.trim().equals(mouse.getMouseId())) {
            throw new IllegalArgumentException("There is already a mouse with the id " + newId);
        }
        mouse.setMouseId(newId);
    }


    /*
     * The setters use the same validations as the constructor, so the data of
     * the population is always valid. If a value is wrong, nothing is changed.
     */
    public void setName(String name) {
        validateText(name, "The name of the population should be set.");
        this.name = name.trim();
    }

    public void setResponsible(String responsible) {
        validateText(responsible, "The  responsible of the population should be set.");
        this.responsible = responsible.trim();
    }

    public void setDaysInLab(int daysInLab) {
        validateDays(daysInLab);
        this.daysInLab = daysInLab;
    }


    public String getName() {
        return name;
    }

    public String getResponsible() {
        return responsible;
    }

    public int getDaysInLab() {
        return daysInLab;
    }

    /**
     * Returns the reference codes of the mice in the population. The array is
     * not received as a parameter because it is already an attribute of the class.
     *
     * @return a new array with the reference codes; its length is the number
     * of mice (empty if there are none)
     */
    public String[] getIds() {
        String[] ids = new String[numMouses];
        for (int i = 0; i < numMouses; i++) {
            ids[i] = mice[i].getMouseId();
        }
        return ids;
    }


    /**
     * Returns the mice of the population, without the empty positions of the
     * internal array. It is a copy, so mice can't be added or removed from
     * outside the class.
     *
     * @return a new array with the mice; its length is the number of mice
     * (empty if there are none)
     */
    public Mouse[] getMousePopulation() {
        Mouse[] population = new Mouse[numMouses];
        for (int i = 0; i < numMouses; i++) {
            population[i] = mice[i];
        }
        return population;
    }

    private int findMouse(String mouseId) {
        if (mouseId == null) {
            return -1;
        }
        for (int i = 0; i < numMouses; i++) {
            if (mice[i].getMouseId().equals(mouseId)) {
                return i;
            }
        }
        return -1;
    }

    private static void validateText(String text, String field) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(field + " cannot  be empty");
        }
    }
    public static boolean isValidDays(int days) {
        return days >= MIN_DAYS && days <= MAX_DAYS && days % CYCLE_DAYS == 0;
    }

    private static void validateDays(int days) {
        if (!isValidDays(days)) {
            throw new IllegalArgumentException("The days in the lab should be a multiple of "
                    + CYCLE_DAYS + " between " + MIN_DAYS + " and " + MAX_DAYS);
        }
    }

}