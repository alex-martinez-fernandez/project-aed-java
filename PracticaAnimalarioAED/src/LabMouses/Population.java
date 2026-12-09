package LabMouses;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;



/**
 * Population of laboratory mice: a name, a person in charge, the days in the
 * lab and its mice. It never allows two mice with the same reference code,
 * and its data is always valid (it is checked in the constructors and setters).
 */
public class Population {


    /** One reproduction cycle lasts 45 days: the days in the lab are a multiple of it. */
    public static final int CYCLE_DAYS = 45;
    public static final int MIN_DAYS = CYCLE_DAYS;        // 1 cycle
    public static final int MAX_DAYS = 14 * CYCLE_DAYS;   // 14 cycles = 630 days
    private String name;
    private String responsible;
    private int daysInLab;


    /**
     * Mice of the population. Key: reference code, value: the mouse.
     * A Map finds, adds and removes a mouse by its code in O(1) on average
     * (the array of the Entrega 1 was O(n)), and its keys can't be repeated.
     * LinkedHashMap (and not HashMap) also keeps the order in which the mice
     * were added, so the list and the CSV keep the order of the file and the
     * simulation can be repeated with the same seed.
     */
    private final Map<String, Mouse> mice = new LinkedHashMap<>();

    /**
     * Creates a virtual population (overload of the constructor that receives
     * the probabilities). It creates NR virtual mice: each one is a male with
     * probability M/100; a male gets each mutation independently (ME/100 and
     * MP/100), and a female gets the mutation in each X separately (HE/100).
     *
     * @param data   values of the virtual population (NR, M, ME, MP, HE, days)
     * @param random random generator; with the same seed, the same mice
     */
    public Population(DataPopulation data, Random random) {
        this("Virtual population", "Simulation", data.getDays());
        for (int i = 0; i < data.getNumMice(); i++) {
            Mouse mouse;
            if (happens(data.getMalePercent(), random)) {
                mouse = new Mouse(Sex.Male, happens(data.getMaleSterilePercent(), random),
                        happens(data.getMalePolygamyPercent(), random));
            } else {
                mouse = new Mouse(Sex.Female, happens(data.getFemaleSterilePercent(), random),
                        happens(data.getFemaleSterilePercent(), random));
            }
            addMouse(mouse);
        }
    }

    /** true with a probability of percent/100: nextInt(100) gives a number from 0 to 99. */
    private static boolean happens(int percent, Random random) {
        return random.nextInt(100) < percent;
    }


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
     * Adds a mouse to the population. O(1) on average.
     *
     * @param mouse mouse to add; must not be {@code null}
     * @throws IllegalArgumentException if the mouse is {@code null} or there is
     *                                  already a mouse with the same reference code
     */
    public void addMouse(Mouse mouse) {
        if (mouse == null) {
            throw new IllegalArgumentException("The mouse can't be null");
        }
        if (mice.containsKey(mouse.getMouseId())) {
            throw new IllegalArgumentException("The mouse with this id is already present in the lab");
        }
        mice.put(mouse.getMouseId(), mouse);
    }

    /**
     * Removes a mouse from the population. O(1) on average.
     *
     * @param mouseId reference code of the mouse to remove
     * @throws IllegalArgumentException if there is no mouse with that reference code
     */
    public void deleteMouse(String mouseId) {
        if (mouseId == null || mice.remove(mouseId) == null) {   // remove returns null if the key is not there
            throw new IllegalArgumentException("There is no mouses with this id in the lab");
        }
    }

    /**
     * Returns the mouse with the given reference code.
     *
     * @param mouseId reference code of the mouse
     * @return the mouse with that reference code
     * @throws IllegalArgumentException if there is no mouse with that reference code
     */
    Mouse getMouse(String mouseId) {

        Mouse mouse;
        if (mouseId == null) {
            mouse = null;
        } else {
            mouse = mice.get(mouseId);
        }
        if (mouse == null) {
            throw new IllegalArgumentException("There is no mouses with this id in the lab");
        }
        return mouse;
    }



    /**
     * Changes the reference code of a mouse, checking that the new code is not
     * used by another mouse. Changing a code to the same code is allowed.
     * The key of the map is updated: the mouse is removed with the old code
     * and added again with the new one.
     *
     * @param oldId current reference code of the mouse
     * @param newId new reference code; must not be blank or used by another mouse
     * @throws IllegalArgumentException if there is no mouse with {@code oldId}, or
     *                                  the new code is blank or already used
     */
    public void changeMouseId(String oldId, String newId) {
        Mouse mouse = getMouse(oldId);
        if (newId != null && mice.containsKey(newId.trim()) && !newId.trim().equals(mouse.getMouseId())) {
            throw new IllegalArgumentException("There is already a mouse with the id " + newId);
        }
        mouse.setMouseId(newId);          // checkea que no este vacio
        // la llave del mapa debe ser el nuevo codigo
        mice.remove(oldId);
        mice.put(mouse.getMouseId(), mouse);
    }


    /*
     * The setters use the same validations as the constructor, so the data of
     * the population is always valid. If a value is wrong, nothing is changed.
     */
    /**
     * @param name new name; must not be {@code null} or blank
     * @throws IllegalArgumentException if the name is not valid (nothing changes)
     */
    public void setName(String name) {
        validateText(name, "The name of the population should be set.");
        this.name = name.trim();
    }

    /**
     * @param responsible new person in charge; must not be {@code null} or blank
     * @throws IllegalArgumentException if it is not valid (nothing changes)
     */
    public void setResponsible(String responsible) {
        validateText(responsible, "The  responsible of the population should be set.");
        this.responsible = responsible.trim();
    }

    /**
     * @param daysInLab new days; a multiple of 45 between 45 and 630
     * @throws IllegalArgumentException if the days are not valid (nothing changes)
     */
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
     * @return a new array with the reference codes, in the order in which the
     *         mice were added (empty if there are none)
     */
    public String[] getIds() {
        return mice.keySet().toArray(new String[0]);
    }

    /**
     * Returns the mice of the population, in the order in which they were added.
     * It is a new array, so mice can't be added or removed from outside the class.
     *
     * @return a new array with the mice (empty if there are none)
     */
    public Mouse[] getMousePopulation() {
        return mice.values().toArray(new Mouse[0]);
    }

    /**
     * Returns the mice sorted by a criterion, with the insertion sort of Unit 5.
     * The mice are copied to an array first, so the population is not changed.
     * Insertion sort is stable and O(n) when the data is almost sorted; O(n^2)
     * in the worst case, which is fine for the size of a registered population.
     *
     * @param criterion how to sort: by reference, birth date or weight
     * @return a new list with all the mice, sorted
     */
    public List<Mouse> getMiceSortedBy(SortCriterion criterion) {
        Mouse[] v = getMousePopulation();          // lo copiamos en un array para no cambiar el mapa
        for (int i = 1; i < v.length; i++) {        // Metodo de insercion
            Mouse x = v[i];
            int j = i - 1;
            while (j >= 0 && compare(v[j], x, criterion) > 0) {
                v[j + 1] = v[j];
                j--;
            }
            v[j + 1] = x;
        }
        return List.of(v);
    }

    /**
     * Compares two mice with a criterion: first by the criterion (birth date,
     * oldest first; weight, heaviest first) and, if they are equal or the
     * criterion is the reference, by the reference code (A to Z).
     *
     * @return negative if a goes before b, positive if a goes after b, 0 if equal
     */
    private static int compare(Mouse a, Mouse b, SortCriterion criterion) {
        int result = 0;
        if (criterion == SortCriterion.BIRTH_DATE) {
            result = a.getBirthDate().compareTo(b.getBirthDate());
        } else if (criterion == SortCriterion.WEIGHT) {
            result = Integer.compare(b.getWeight(), a.getWeight());
        }
        if (result == 0) {
            result = a.getMouseId().compareTo(b.getMouseId());
        }
        return result;
    }

    public int getNumMice() {
        return mice.size();
    }

    private static void validateText(String text, String field) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(field + " cannot  be empty");
        }
    }
    /**
     * Tells if a number of days is valid for a population: a multiple of
     * {@link #CYCLE_DAYS} between {@link #MIN_DAYS} and {@link #MAX_DAYS}.
     * It is also used by DataPopulation and InputFile, so the rule is written once.
     */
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