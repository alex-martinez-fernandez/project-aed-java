package FileManager;

import LabMouses.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class CsvFileTest {

    private static File tempFile() throws IOException {
        File file = File.createTempFile("population", ".csv");
        file.deleteOnExit();
        return file;
    }

    private static void write(File file, String text) throws IOException {
        Files.writeString(file.toPath(), text, StandardCharsets.UTF_8);
    }

    private static Mouse male(String id, boolean x, boolean y) {
        return new Mouse(id, LocalDate.of(2026, 1, 1), 25, Sex.Male, 37.5f, "obs",
                new Chromosome(ChromosomeType.X, x), new Chromosome(ChromosomeType.Y, y));
    }

    private static Mouse female(String id, boolean x1, boolean x2) {
        return new Mouse(id, LocalDate.of(2025, 6, 15), 30, Sex.Female, 36.0f, "",
                new Chromosome(ChromosomeType.X, x1), new Chromosome(ChromosomeType.X, x2));
    }

    @Test
    @DisplayName("Una poblacion vacia se guarda y se recupera")
    void saveAndLoadEmptyPopulation() throws IOException {
        File file = tempFile();
        Population original = new Population("Vacia", "Ana", 90);
        OutputFile.savePopulationInFile(original, file);

        Population loaded = InputFile.getPopulationFromFile(file);
        assertEquals("Vacia", loaded.getName());
        assertEquals("Ana", loaded.getResponsible());
        assertEquals(90, loaded.getDaysInLab());
        assertEquals(0, loaded.getIds().length);
    }

    @Test
    @DisplayName("Una poblacion con machos y hembras se guarda y se recupera igual")
    void saveAndLoadPopulationWithMice() throws IOException {
        File file = tempFile();
        Population original = new Population("Pop", "Ana", 45);
        original.addMouse(male("M1", true, false));
        original.addMouse(female("H1", true, true));
        OutputFile.savePopulationInFile(original, file);

        Population loaded = InputFile.getPopulationFromFile(file);
        Mouse[] mice = loaded.getMousePopulation();
        assertEquals(2, mice.length);

        Mouse m = mice[0];
        assertEquals("M1", m.getMouseId());
        assertEquals(LocalDate.of(2026, 1, 1), m.getBirthDate());
        assertEquals(25, m.getWeight());
        assertEquals(Sex.Male, m.getSex());
        assertEquals(37.5f, m.getTemperature());
        assertTrue(m.isSterile());
        assertFalse(m.isPolygamous());

        Mouse h = mice[1];
        assertEquals(Sex.Female, h.getSex());
        assertTrue(h.isSterile());
    }

    @Test
    @DisplayName("El fichero de ejemplo se carga sin errores")
    void exampleFileLoads() throws IOException {
        Population loaded = InputFile.getPopulationFromFile(new File("poblacion_ejemplo.csv"));
        assertEquals("Plantilla Atleti", loaded.getName());
        assertEquals(13, loaded.getIds().length);
    }

    @Test
    @DisplayName("Ficheros incorrectos lanzan excepcion")
    void wrongFilesThrow() throws IOException {
        File file = tempFile();

        write(file, "");
        assertThrows(IllegalArgumentException.class, () -> InputFile.getPopulationFromFile(file));

        write(file, "esto no es la cabecera\n");
        assertThrows(IllegalArgumentException.class, () -> InputFile.getPopulationFromFile(file));

        // only the header: there is no POBLACION row
        write(file, OutputFile.HEADER + "\n");
        assertThrows(IllegalArgumentException.class, () -> InputFile.getPopulationFromFile(file));

        // repeated reference code
        write(file, OutputFile.HEADER + "\n"
                + "POBLACION;Pop;Ana;45;;;;;;;;;\n"
                + "RATON;;;;M1;2026-01-01;25;MACHO;37.0;;false;;false\n"
                + "RATON;;;;M1;2026-01-01;25;MACHO;37.0;;false;;false\n");
        assertThrows(IllegalArgumentException.class, () -> InputFile.getPopulationFromFile(file));

        // a male with a value in mutacionX2
        write(file, OutputFile.HEADER + "\n"
                + "POBLACION;Pop;Ana;45;;;;;;;;;\n"
                + "RATON;;;;M1;2026-01-01;25;MACHO;37.0;;false;true;false\n");
        assertThrows(IllegalArgumentException.class, () -> InputFile.getPopulationFromFile(file));

        // temperature out of range
        write(file, OutputFile.HEADER + "\n"
                + "POBLACION;Pop;Ana;45;;;;;;;;;\n"
                + "RATON;;;;M1;2026-01-01;25;MACHO;50.0;;false;;false\n");
        assertThrows(IllegalArgumentException.class, () -> InputFile.getPopulationFromFile(file));
    }

    @Test
    @DisplayName("Un CSV de la Entrega 1 con 30 dias se detecta y se carga con dias nuevos")
    void oldFileWithNewDays() throws IOException {
        File file = tempFile();
        write(file, OutputFile.HEADER + "\n"
                + "POBLACION;Antigua;Ana;30;;;;;;;;;\n"
                + "RATON;;;;M1;2026-01-01;25;MACHO;37.0;;false;;false\n");

        assertEquals(30, InputFile.readDays(file));
        assertTrue(InputFile.isOldDays(30));
        assertFalse(InputFile.isOldDays(45));      // valid now
        assertFalse(InputFile.isOldDays(700));     // not valid in the Entrega 1 either

        Population loaded = InputFile.getPopulationFromFile(file, 90);
        assertEquals(90, loaded.getDaysInLab());
        assertEquals(1, loaded.getNumMice());
        
        assertThrows(IllegalArgumentException.class, () -> InputFile.getPopulationFromFile(file));
    }

    @Test
    @DisplayName("Un fichero que no existe lanza IOException")
    void missingFileThrows() {
        assertThrows(IOException.class,
                () -> InputFile.getPopulationFromFile(new File("no_existe_12345.csv")));
    }
}