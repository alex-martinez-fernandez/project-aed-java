package Simulation;

import LabMouses.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class FamilyTest {

    private static List<Mouse> mice(int n, Sex sex, boolean mut1, boolean mut2) {
        List<Mouse> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            list.add(new Mouse(sex, mut1, mut2));
        }
        return list;
    }

    @Test
    @DisplayName("Las crias heredan un cromosoma de cada padre con sus mutaciones")
    void inheritance() {
        Random random = new Random(5);
        Mouse father = new Mouse(Sex.Male, true, false);     // X mutated, Y normal
        Mouse mother = new Mouse(Sex.Female, true, true);    // both X mutated
        for (int i = 0; i < 100; i++) {
            Mouse pup = Simulation.makePup(father, mother, random);
            assertTrue(pup.getCr1().isMutated());            // the X of the mother is always mutated
            if (pup.getSex() == Sex.Male) {
                assertFalse(pup.isPolygamous());            // the Y of the father is normal
            } else {
                assertTrue(pup.isSterile());                // X of the mother + X of the father, both mutated
            }
        }
    }

    @Test
    @DisplayName("Familia regular: entre 2 y 9 crias")
    void regularFamily() {
        Family family = new RegularFamily(new Mouse(Sex.Male, false, false), new Mouse(Sex.Female, false, false));
        for (int seed = 0; seed < 30; seed++) {
            int pups = family.listTheMouseReproduced(new Random(seed)).size();
            assertTrue(pups >= 2 && pups <= 9, "pups: " + pups);
        }
    }

    @Test
    @DisplayName("Macho esteril sin machos fertiles en la poblacion: ninguna cria")
    void maleSterilFamilyWithoutFertileMales() {
        Family family = new MaleSterilFamily(new Mouse(Sex.Male, true, false),
                mice(10, Sex.Female, false, false), new ArrayList<>());
        assertTrue(family.listTheMouseReproduced(new Random(1)).isEmpty());
    }

    @Test
    @DisplayName("Todas las hembras esteriles: ninguna cria")
    void femaleSterilFamily() {
        Family family = new FemaleSterilFamily(new Mouse(Sex.Male, false, false), mice(3, Sex.Female, true, true));
        assertTrue(family.listTheMouseReproduced(new Random(1)).isEmpty());
    }
}