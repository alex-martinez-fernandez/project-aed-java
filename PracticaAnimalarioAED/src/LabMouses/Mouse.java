package LabMouses;
import java.time.LocalDate;
/**
 * Laboratory mouse with its biological data and its pair of sex chromosomes.
 * Sterility and polygamy are not stored as attributes: they are derived from
 * the state of the chromosomes, so they can never contradict it.
 *   A male has one X chromosome and one Y chromosome. He is sterile if his X
 *       is mutated and polygamous if his Y is mutated.
 *   A female has two X chromosomes. She is sterile only if both X are mutated,
 *       and she is never polygamous.
 *
 */
public class Mouse {

    public static final double MIN_TEMPERATURE = 30.0;
    public static final double MAX_TEMPERATURE = 45.0;

    public static final String VIRTUAL_PREFIX = "V";
    /** Number of virtual mice created, to give each one a different code (V1, V2...). */
    private static int virtualCount = 0;

    /**
     * Creates a virtual mouse, used in the simulation: overload of the
     * constructor with only the sex and the chromosomes. It has no birth date,
     * weight or temperature, and it gets an automatic code (V1, V2...).
     * The pups of the simulation are created with it, receiving the
     * chromosomes inherited from their parents.
     *
     * @param sex sex of the mouse; must not be {@code null}
     * @param cr1 first sex chromosome; must be an X chromosome
     * @param cr2 second sex chromosome; Y for a male, X for a female
     * @throws IllegalArgumentException if the chromosomes don't match the sex
     */
    public Mouse(Sex sex, Chromosome cr1, Chromosome cr2) {
        validateChromosomes(sex, cr1, cr2);
        virtualCount++;
        this.mouseId = VIRTUAL_PREFIX + virtualCount;
        this.birthDate = null;
        this.weight = 0;
        this.sex = sex;
        this.temperature = 0;
        this.observations = "";
        this.cr1 = cr1;
        this.cr2 = cr2;
    }

    /**
     * Creates a virtual mouse from its sex and its mutations (another overload).
     * The types of the chromosomes come from the sex (XY or XX), so an
     * impossible configuration can't be created.
     *
     * @param sex        sex of the mouse; must not be {@code null}
     * @param mutationX1 {@code true} if the first X is mutated
     * @param mutation2  {@code true} if the second chromosome (Y of a male,
     *                   second X of a female) is mutated
     */
    public Mouse(Sex sex, boolean mutationX1, boolean mutation2) {
        this(sex, new Chromosome(ChromosomeType.X, mutationX1),
                new Chromosome(sex == Sex.Male ? ChromosomeType.Y : ChromosomeType.X, mutation2));
    }

    /** @return {@code true} if it is a virtual mouse (it has no birth date) */
    public boolean isVirtual() {
        return birthDate == null;
    }

    private String mouseId ; //not final cause the task description says it can change
    private final LocalDate birthDate; //En formato AAAA-MM-DD
    private int weight;// in grams
    private final Sex sex;// same as in mouseId
    private float temperature;
    private String observations;
    private final Chromosome cr1;
    private final Chromosome cr2;

    /**
     * Creates a mouse after validating its reference code, date of birth,
     * sex and chromosomes, weight and temperature. The reference code and the
     * observations are stored without leading or trailing spaces.
     *
     * @param mouseId      reference code; must not be {@code null} or blank
     * @param birthDate    date of birth; must not be {@code null}
     * @param weight       weight in grams; must be positive
     * @param sex          sex of the mouse; must not be {@code null}
     * @param temperature  body temperature, in ºC; between {@link #MIN_TEMPERATURE}
     *                     and {@link #MAX_TEMPERATURE}
     * @param observations free-text observations; {@code null} is stored as an empty text
     * @param cr1          first sex chromosome; must be an X chromosome
     * @param cr2          second sex chromosome; Y for a male, X for a female
     * @throws IllegalArgumentException if any of the validated values is not valid
     */
    public Mouse (String mouseId, LocalDate birthDate, int weight, Sex sex, float temperature, String observations, Chromosome cr1, Chromosome cr2){
        validatemouseId(mouseId);
        validateBirthDate( birthDate);
        validateChromosomes(sex, cr1, cr2);
        validateWeight(weight);
        validateTemperature(temperature);

        this.mouseId= mouseId.trim();
        this.birthDate=birthDate;
        this.weight=weight;
        this.sex=sex;
        this.temperature=temperature;
        this.observations= (observations == null) ? "" : observations.trim();
        this.cr1=cr1;
        this.cr2=cr2;
    }
//Add the vaalidation condition in observations so that --> when the object is instanciated also has the condition
    //not only when is setted
    /**
     * Tells whether the mouse is sterile, based on its X chromosomes.
     *  A male is sterile if his only X chromosome is mutated.
     *  A female is sterile only if both of her X chromosomes are mutated.
     *
     * @return {@code true} if the mouse is sterile, {@code false} otherwise
     */
    public boolean isSterile(){
        if( sex == Sex.Male){
            return cr1.isMutated();
        }
        return cr1.isMutated() && cr2.isMutated();
    }


    /**
     * Tells whether the mouse is polygamous. Only a male whose Y chromosome
     * is mutated can be polygamous.
     *
     * @return {@code true} if the mouse is polygamous, {@code false} otherwise
     */
    public boolean isPolygamous(){
        return sex == Sex.Male && cr2.isMutated();
    }

    /**
     * Changes the reference code of the mouse. It is package-private because
     * the uniqueness of the code inside the population can't be checked here:
     * it has to be changed through {@link Population#changeMouseId(String, String)}.
     *
     * @param mouseId new reference code; must not be {@code null} or blank
     * @throws IllegalArgumentException if the code is {@code null} or blank
     */
    void setMouseId(String mouseId) {
        validatemouseId(mouseId);
        this.mouseId = mouseId.trim();
    }

    /**
     * @param weight new weight in grams; must be positive
     * @throws IllegalArgumentException if the weight is not valid (nothing changes)
     */
    public void setWeight(int weight) {
        validateWeight(weight);
        this.weight = weight;
    }

    /**
     * @param temperature new temperature, between {@link #MIN_TEMPERATURE} and {@link #MAX_TEMPERATURE}
     * @throws IllegalArgumentException if the temperature is not valid (nothing changes)
     */
    public void setTemperature(float temperature) {
        validateTemperature(temperature);
        this.temperature = temperature;
    }

    /** @param observations new observations; {@code null} is stored as an empty text */
    public void setObservations(String observations) {
        this.observations = (observations == null) ? "" : observations;
    }

    public String getMouseId() {
        return mouseId;
    }
    public LocalDate getBirthDate() {
        return birthDate;
    }
    public int getWeight() {
        return weight;
    }
    public Sex getSex (){
        return sex;
    }
    public float getTemperature() {
        return temperature;
    }
    public String getObservations() {
        return observations;
    }
    public Chromosome getCr1() {
        return cr1;
    }
    public Chromosome getCr2() {
        return cr2;
    }

    @Override
    public String toString() {
        return "Mouse " + mouseId + " (" + sex + ", sterile: " + isSterile()
                + ", polygamous: " + isPolygamous() + ")";
    }

    private static void validatemouseId(String mouseId) {
        if (mouseId == null || mouseId.isBlank()) {
            throw new IllegalArgumentException("The reference code can't be null or blank");
        }//if we set another reference it has to be unique
    }

    private static void validateBirthDate(LocalDate birthDate) {
        if (birthDate == null) {
            throw new IllegalArgumentException("The birthDate can't be null");
        }
    }

    private static void validateWeight(int weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("The weight has to be a positive integer (in grams)");
        }
    }

    private static void validateTemperature(double temperature) {
        if (temperature < MIN_TEMPERATURE || temperature > MAX_TEMPERATURE) {
            throw new IllegalArgumentException(
                    "The temperature has to be between" + MIN_TEMPERATURE + " and " + MAX_TEMPERATURE + " ºC");
        }
    }

    /**
     * Checks the sex and the chromosomes of a mouse: the sex and both chromosomes
     * must not be {@code null}, the first chromosome must be an X chromosome, and
     * the second one must be Y for a male and X for a female.
     *
     * @param sex    sex of the mouse
     * @param firstX first chromosome
     * @param second second chromosome
     * @throws IllegalArgumentException if the sex or a chromosome is missing, or
     *                                  if the chromosomes don't match the sex
     */
    private static void validateChromosomes(Sex sex, Chromosome firstX, Chromosome second) {
        if (sex == null) {
            throw new IllegalArgumentException("The sex id mandatory");
        }
        if (firstX == null || second == null) {
            throw new IllegalArgumentException("chromosomes missing");
        }
        if (firstX.getType() != ChromosomeType.X) {
            throw new IllegalArgumentException("The first chromosome has to be X");
        }
        if (sex == sex.Male && second.getType() != ChromosomeType.Y) {
            throw new IllegalArgumentException("The second chromosome for male has to be Y");
        }
        if (sex == sex.Female && second.getType() != ChromosomeType.X) {
            throw new IllegalArgumentException("The second chromosome for female has to be X");
        }
    }
}