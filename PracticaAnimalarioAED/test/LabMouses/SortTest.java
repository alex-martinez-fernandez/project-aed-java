package LabMouses;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SortTest {
    private Population population;

    private static Mouse mouse(String id, String birthDate, int weight) {
        return new Mouse(id, LocalDate.parse(birthDate), weight, Sex.Female, 37f, "",
                new Chromosome(ChromosomeType.X, false), new Chromosome(ChromosomeType.X, false));
    }

    private static String[] ids(List<Mouse> mice) {
        String[] ids = new String[mice.size()];
        for (int i = 0; i < mice.size(); i++) {
            ids[i] = mice.get(i).getMouseId();
        }
        return ids;
    }

    @BeforeEach
    void setUp() {
        population = new Population("Pop", "Ana", 45);
        population.addMouse(mouse("C", "2025-01-01", 30));
        population.addMouse(mouse("A", "2025-06-01", 20));
        population.addMouse(mouse("D", "2024-01-01", 30));
        population.addMouse(mouse("B", "2025-01-01", 25));
    }

    @Test
    @DisplayName("Por referencia: orden alfabetico ascendente")
    void sortByReference() {
        assertArrayEquals(new String[]{"A", "B", "C", "D"},
                ids(population.getMiceSortedBy(SortCriterion.REFERENCE)));
    }

    @Test
    @DisplayName("Por nacimiento: del mas antiguo al mas reciente, empate por referencia")
    void sortByBirthDate() {
        assertArrayEquals(new String[]{"D", "B", "C", "A"},
                ids(population.getMiceSortedBy(SortCriterion.BIRTH_DATE)));
    }

    @Test
    @DisplayName("Por peso: de mayor a menor, empate por referencia")
    void sortByWeight() {
        assertArrayEquals(new String[]{"C", "D", "B", "A"},
                ids(population.getMiceSortedBy(SortCriterion.WEIGHT)));
    }

    @Test
    @DisplayName("Ordenar no cambia la poblacion")
    void sortDoesNotChangeThePopulation() {
        population.getMiceSortedBy(SortCriterion.WEIGHT);
        assertArrayEquals(new String[]{"C", "A", "D", "B"}, population.getIds());
    }

    @Test
    @DisplayName("Una poblacion vacia devuelve una lista vacia")
    void emptyPopulation() {
        assertTrue(new Population("V", "Ana", 45).getMiceSortedBy(SortCriterion.REFERENCE).isEmpty());
    }
}