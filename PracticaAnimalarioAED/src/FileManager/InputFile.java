package FileManager;

import LabMouses.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;


public class InputFile {
    public static Population getPopulationFromFile(File file) throws IOException {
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
                    population = populationFromCSV(fields);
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
        //fields se usa como array the guarda todos los campos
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
        //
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

    private static Population populationFromCSV(String[] f) {
        String name = f[1];
        String responsible = f[2];
        int days = Integer.parseInt(f[3].trim());
        return new Population(name, responsible, days);
    }

}
