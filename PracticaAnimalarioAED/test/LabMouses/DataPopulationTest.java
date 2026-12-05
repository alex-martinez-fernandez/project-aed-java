package LabMouses;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class DataPopulationTest {

    @Test
    @DisplayName("Valores fuera de rango lanzan excepcion")
    void invalidValuesThrow() {
        assertThrows(IllegalArgumentException.class, () -> new DataPopulation(0, 50, 0, 0, 0, 45));
        assertThrows(IllegalArgumentException.class, () -> new DataPopulation(201, 50, 0, 0, 0, 45));
        assertThrows(IllegalArgumentException.class, () -> new DataPopulation(10, 101, 0, 0, 0, 45));
        assertThrows(IllegalArgumentException.class, () -> new DataPopulation(10, 50, -1, 0, 0, 45));
        assertThrows(IllegalArgumentException.class, () -> new DataPopulation(10, 50, 0, 0, 0, 50));
        assertDoesNotThrow(() -> new DataPopulation(200, 100, 100, 100, 100, 630));
    }

    @Test
    @DisplayName("El constructor sobrecargado de Population crea NR ratones virtuales")
    void virtualPopulationHasNrMice() {
        Population p = new Population(new DataPopulation(50, 50, 10, 10, 10, 90), new Random(1));
        assertEquals(50, p.getNumMice());
        assertEquals(90, p.getDaysInLab());
        for (Mouse m : p.getMousePopulation()) {
            assertTrue(m.isVirtual());
        }
    }

    @Test
    @DisplayName("M=100 y ME=100: todos machos y todos esteriles")
    void allMalesSterile() {
        Population p = new Population(new DataPopulation(50, 100, 100, 0, 0, 45), new Random(1));
        for (Mouse m : p.getMousePopulation()) {
            assertEquals(Sex.Male, m.getSex());
            assertTrue(m.isSterile());
            assertFalse(m.isPolygamous());
        }
    }

    @Test
    @DisplayName("M=0: todas hembras; HE=0 sin mutaciones y HE=100 todas esteriles")
    void allFemales() {
        for (Mouse m : new Population(new DataPopulation(50, 0, 100, 100, 0, 45), new Random(1)).getMousePopulation()) {
            assertEquals(Sex.Female, m.getSex());
            assertFalse(m.getCr1().isMutated() || m.getCr2().isMutated());
        }
        for (Mouse m : new Population(new DataPopulation(50, 0, 0, 0, 100, 45), new Random(1)).getMousePopulation()) {
            assertTrue(m.isSterile());
        }
    }

    @Test
    @DisplayName("La misma semilla genera los mismos ratones")
    void sameSeedSameMice() {
        DataPopulation data = new DataPopulation(100, 50, 30, 30, 30, 45);
        Mouse[] a = new Population(data, new Random(42)).getMousePopulation();
        Mouse[] b = new Population(data, new Random(42)).getMousePopulation();
        for (int i = 0; i < a.length; i++) {
            assertEquals(a[i].getSex(), b[i].getSex());
            assertEquals(a[i].getCr1().isMutated(), b[i].getCr1().isMutated());
            assertEquals(a[i].getCr2().isMutated(), b[i].getCr2().isMutated());
        }
    }
}