package FileManager;

import LabMouses.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;


/**
 * Reads a population from a CSV file and checks it. It never talks with the
 * user: errors are thrown to Main. If any line is wrong, no population is
 * returned, so the active population of the program is not changed.
 */
public class InputFile {

    /** Limits of the days in the lab in the first part of the project (Entrega 1). */
    public static final int OLD_MIN_DAYS = 1;
    public static final int OLD_MAX_DAYS = 269;

    /**
     * Tells if some days were valid in the Entrega 1 (1-269) but are not valid
     * now (multiple of 45 between 45 and 630). For example, 30.
     */
    public static boolean isOldDays(int days) {
        return !Population.isValidDays(days) && days >= OLD_MIN_DAYS && days <= OLD_MAX_DAYS;
    }

    /**
     * Reads only the days in the lab of a file (the POBLACION row, after the
     * header), so Main can know if it must ask for new days before loading it.
     *
     * @param file CSV file
     * @return the days of the file, or 0 if the file doesn't start as expected
     *         (then getPopulationFromFile will explain the error)
     * @throws IOException if the file can't be read
     */
    public static int readDays(File file) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String header = br.readLine();
            String line = br.readLine();
            if (header == null || !header.equals(OutputFile.HEADER) || line == null) {
                return 0;
            }
            String[] fields = splitCSV(line);
            if (!fields[0].equals("POBLACION")) {
                return 0;
            }
            return Integer.parseInt(fields[3].trim());
        }
    }

    /**
     * Reads a population keeping the days of the file. A file of the
     * Entrega 1 with days that are not valid any more is rejected.
     *
     * @param file CSV file
     * @return the population of the file, with its mice
     * @throws IOException              if the file can't be read
     * @throws IllegalArgumentException if the file is not valid
     */
    public static Population getPopulationFromFile(File file) throws IOException {
        return getPopulationFromFile(file, 0);
    }


    /**
     * Reads a population from a CSV file (overload used for the files of the
     * Entrega 1). If the days of the file are old days (see isOldDays) and
     * newDays is not 0, the population is created with newDays. The file is
     * not changed.
     *
     * @param file    CSV file
     * @param newDays days to use instead of the old days of the file; 0 to keep them
     * @return the population of the file, with its mice
     * @throws IOException              if the file can't be read
     * @throws IllegalArgumentException if the file is not valid
     */
    public static Population getPopulationFromFile(File file, int newDays) throws IOException {
        // asi no nos tenemos que preocupar de cerrarla.
        try (BufferedReader br = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {

            String line = br.readLine();
            if (line == null) {
                throw new IllegalArgumentException("The file is empty");
            }
            if (!line.equals(OutputFile.HEADER)) {
                throw new IllegalArgumentException("Line 1: it is not the expected header");
            }

            Population population = null;

            while ((line = br.readLine()) != null) { //lee la linea, la guarda en line y verifica que no sea nula
                String[] fields = splitCSV(line);       // throws si no hay 13 columnas
                String type = fields[0];
                if (type.equals("POBLACION")) {
                    if (population != null) { // si no es nula no deja pero si es nula la crea
                        throw new IllegalArgumentException("there can only be one POBLACION row");
                    }
                    population = populationFromCSV(fields, newDays);
                } else if (type.equals("RATON")) {
                    if (population == null) {
                        throw new IllegalArgumentException("the POBLACION row must be before the mice");
                    }
                    population.addMouse(mouseFromCSV(fields));
                } else {
                    throw new IllegalArgumentException("unknown row type \"" + type + "\"");
                }
            }
            if (population == null) {
                throw new IllegalArgumentException("The file has no POBLACION row");
            }
            return population;
        }
    }

    /**
     * Divides a line into its 13 fields, reading it character by character.
     * It doesn't use line.split, because split removes the empty fields at
     * the end of the line.
     *
     * @throws IllegalArgumentException if the line doesn't have exactly 13 fields
     */
    private static String[] splitCSV(String line) { //si utilizasemos line.split eliminaria los campos vacios
        //fields se usa como array que guarda todos los campos
        String[] fields = new String[OutputFile.NUM_COLUMNS];
        int numFields = 0; // cuantos campos llevamos
        String field = ""; // campo que construimos letra a letra

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == OutputFile.DELIMITER) { // no se usa equals porque es un primitivo
                // En el bucle una vez se cruce con el delimitador se termina el campo actual
                if (numFields < fields.length) {
                    fields[numFields] = field;
                }
                numFields++;
                field = "";
            } else {
                field = field + c;
            }
        }
        if (numFields < fields.length) {
            fields[numFields] = field;
        }
        numFields++;

        if (numFields != fields.length) { //si no hay exactamente 13 campos lanza error
            throw new IllegalArgumentException("expected " + fields.length
                    + " columns but found " + numFields);
        }
        return fields;
    }

    /**
     * Creates the population of a POBLACION row. The constructor of Population
     * checks the data.
     */
    private static Population populationFromCSV(String[] f, int newDays) {
        String name = f[1];
        String responsible = f[2];
        int days = Integer.parseInt(f[3].trim());
        if (newDays != 0 && isOldDays(days)) {
            days = newDays;               // dias entrega 1 remplazados por los nuevos
        }
        return new Population(name, responsible, days);
    }

    /**
     * Creates the mouse of a RATON row: converts each field to its type and
     * builds the chromosomes from the sex (MACHO: X and Y, HEMBRA: X and X).
     * The constructor of Mouse checks all the rules.
     *
     * @throws IllegalArgumentException if a field is not valid
     */
    private static Mouse mouseFromCSV(String[] f) {
        String id = f[4];

        LocalDate birthDate;
        try {
            birthDate = LocalDate.parse(f[5].trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("wrong date " + f[5] + ", expected YYYY-MM-DD");
        }

        int weight = Integer.parseInt(f[6].trim());
        float temperature = Float.parseFloat(f[8].trim());
        String observations = f[9];

        Sex sex;
        Chromosome cr1 = new Chromosome(ChromosomeType.X, readBoolean(f[10]));
        Chromosome cr2;
        if (f[7].equals("MACHO")) {
            sex = Sex.Male;
            if (!f[11].isEmpty()) {
                throw new IllegalArgumentException("a male can't have mutacionX2");
            }
            cr2 = new Chromosome(ChromosomeType.Y, readBoolean(f[12]));
        } else if (f[7].equals("HEMBRA")) {
            sex = Sex.Female;
            if (!f[12].isEmpty()) {
                throw new IllegalArgumentException("a female can't have mutacionY");
            }
            cr2 = new Chromosome(ChromosomeType.X, readBoolean(f[11]));
        } else {
            throw new IllegalArgumentException("the sex must be MACHO or HEMBRA, not \"" + f[7] + "\"");
        }

        return new Mouse(id, birthDate, weight, sex, temperature, observations, cr1, cr2);
        // El contructor raton valida los datos
    }

    //parseBoolean nunca tiene excepcion

    /**
     * Reads a mutation. Only "true" and "false" are accepted, because
     * Boolean.parseBoolean never fails and would read a typo as false.
     */
    private static boolean readBoolean(String text) {
        if (text.equals("true")) {
            return true;
        }
        if (text.equals("false")) {
            return false;
        }
        throw new IllegalArgumentException("a mutation must be true or false, not " + text );
    }
}