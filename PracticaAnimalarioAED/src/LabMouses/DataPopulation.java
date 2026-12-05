package LabMouses;

public class DataPopulation {

    public static final int MAX_INITIAL_MICE = 200;

    private final int numMice;               // NR
    private final int malePercent;           // M  (females: 100 - M)
    private final int maleSterilePercent;    // ME: X of a male mutated
    private final int malePolygamyPercent;   // MP: Y of a male mutated
    private final int femaleSterilePercent;  // HE: each X of a female mutated
    private final int days;

    public DataPopulation(int numMice, int malePercent, int maleSterilePercent,
                          int malePolygamyPercent, int femaleSterilePercent, int days) {
        if (numMice < 1 || numMice > MAX_INITIAL_MICE) {
            throw new IllegalArgumentException("NR must be between 1 and " + MAX_INITIAL_MICE);
        }
        validatePercent(malePercent, "M");
        validatePercent(maleSterilePercent, "ME");
        validatePercent(malePolygamyPercent, "MP");
        validatePercent(femaleSterilePercent, "HE");
        if (!Population.isValidDays(days)) {
            throw new IllegalArgumentException("The days must be a multiple of " + Population.CYCLE_DAYS
                    + " between " + Population.MIN_DAYS + " and " + Population.MAX_DAYS);
        }
        this.numMice = numMice;
        this.malePercent = malePercent;
        this.maleSterilePercent = maleSterilePercent;
        this.malePolygamyPercent = malePolygamyPercent;
        this.femaleSterilePercent = femaleSterilePercent;
        this.days = days;
    }

    private static void validatePercent(int value, String name) {
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException(name + " must be between 0 and 100");
        }
    }

    public int getNumMice() { return numMice; }
    public int getMalePercent() { return malePercent; }
    public int getMaleSterilePercent() { return maleSterilePercent; }
    public int getMalePolygamyPercent() { return malePolygamyPercent; }
    public int getFemaleSterilePercent() { return femaleSterilePercent; }
    public int getDays() { return days; }

    @Override
    public String toString() {
        return "NR=" + numMice + ", M=" + malePercent + "%, ME=" + maleSterilePercent + "%, MP="
                + malePolygamyPercent + "%, HE=" + femaleSterilePercent + "%, days=" + days;
    }
}