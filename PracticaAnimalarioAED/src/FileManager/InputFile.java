package FileManager;

import LabMouses.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;


public class InputFile {

    public static final int OLD_MIN_DAYS = 1;
    public static final int OLD_MAX_DAYS = 269;

    public static boolean isOldDays(int days) {
        return !Population.isValidDays(days) && days >= OLD_MIN_DAYS && days <= OLD_MAX_DAYS;
    }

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

    public static Population getPopulationFromFile(File file) throws IOException {
        return getPopulationFromFile(file, 0);
    }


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

    private static Population populationFromCSV(String[] f, int newDays) {
        String name = f[1];
        String responsible = f[2];
        int days = Integer.parseInt(f[3].trim());
        if (newDays != 0 && isOldDays(days)) {
            days = newDays;               // dias entrega 1 remplazados por los nuevos
        }
        return new Population(name, responsible, days);
    }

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
