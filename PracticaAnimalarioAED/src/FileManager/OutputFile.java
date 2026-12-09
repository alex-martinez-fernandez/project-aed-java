package FileManager;
import LabMouses.*;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Writes a population and its mice to a CSV file (UTF-8, fields separated by
 * ';'). It defines the format of the file: delimiter, header and columns.
 * It never talks with the user: errors are thrown to Main.
 */
public class OutputFile {

    /** Character that separates the fields. InputFile uses the same one. */
    public static final char DELIMITER = ';';

    /** Number of columns of every row. */
    static final int NUM_COLUMNS = 13;

    /** First line of every file: the names of the 13 columns. */
    public static final String HEADER = "tipo;nombrePoblacion;responsable;dias;codigo;fechaNacimiento;"
            + "peso;sexo;temperatura;observaciones;mutacionX1;mutacionX2;mutacionY";

    /** The same delimiter as a String, to join texts with + */
    // we have ultiple options : Github comment to explain our decision
    static final String SEP = String.valueOf(DELIMITER);

    /**
     * Saves the population in the file. If the file exists, it is overwritten.
     * It doesn't catch the IOException: the main decides what to tell the user.
     *
     * @param population population to save (it can have no mice)
     * @param file       file where it is saved
     * @throws IOException if the file can't be written (folder doesn't exist, no permissions...)
     */
    public static void savePopulationInFile(Population population, File file) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            bw.write(HEADER);
            bw.newLine();
            bw.write(populationToCSV(population));
            bw.newLine();
            for (Mouse m : population.getMousePopulation()) {
                bw.write(mouseToCSV(m));
                bw.newLine();
            }
        }
    }

    /** Population -> POBLACION row. The 9 columns of the mouse are left empty. */
    private static String populationToCSV(Population p) {
        return "POBLACION" + SEP + p.getName() + SEP + p.getResponsible() + SEP
                + p.getDaysInLab() + ";;;;;;;;;";
    }

    /** Mouse -> RATON row. The 3 columns of the population are left empty. */
    private static String mouseToCSV(Mouse m) {
        String sex;
        String x1 = String.valueOf(m.getCr1().isMutated());  // the first X
        String x2;
        String y;
        if (m.getSex() == Sex.Male) {
            sex = "MACHO";
            x2 = "";                                          // a male has no second X
            y = String.valueOf(m.getCr2().isMutated());
        } else {
            sex = "HEMBRA";
            x2 = String.valueOf(m.getCr2().isMutated());
            y = "";                                           // a female has no Y
        }
        return "RATON;;;;" + m.getMouseId() + SEP + m.getBirthDate() + SEP + m.getWeight() + SEP
                + sex + SEP + m.getTemperature() + SEP + m.getObservations() + SEP
                + x1 + SEP + x2 + SEP + y;
    }
}