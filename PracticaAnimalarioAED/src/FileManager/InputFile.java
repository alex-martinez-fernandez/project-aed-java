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
        }
    }

}
