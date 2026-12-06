package Simulation;
import LabMouses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Simulation {

    public static List<Mouse> litter(Mouse father, Mouse mother, int[] sizes, int[] percents, Random random) {
        List<Mouse> pups = new ArrayList<>(); // lista vacia para las crias
        int n = litterSize(sizes, percents, random); // sortean cuantas nacen
        for (int i = 0; i < n; i++) {
            pups.add(makePup(father, mother, random)); // crea cada cria y la añade
        }
        return pups;
    }


    public static int litterSize(int[] sizes, int[] percents, Random random) {
        int r = random.nextInt(100);
        int accumulated = 0;
        for (int i = 0; i < sizes.length; i++) {
            accumulated += percents[i];
            if (r < accumulated) {
                return sizes[i];
            }
        }
        return sizes[sizes.length - 1];
    }

    public static Mouse makePup(Mouse father, Mouse mother, Random random) {
        // 50 %: the father gives his X (cr1) or his Y (cr2)
        Chromosome fromFather;
        if (random.nextBoolean()) {
            fromFather = father.getCr1();
        } else {
            fromFather = father.getCr2();
        }

        // 50 %: the mother gives one of her two X
        Chromosome fromMother;
        if (random.nextBoolean()) {
            fromMother = mother.getCr1();
        } else {
            fromMother = mother.getCr2();
        }

        // X from the father -> female (XX); Y from the father -> male (XY)
        Sex sex;
        if (fromFather.getType() == ChromosomeType.X) {
            sex = Sex.Female;
        } else {
            sex = Sex.Male;
        }

        // cr1 is always the X of the mother; cr2 is the one of the father (X or Y)
        return new Mouse(sex, fromMother, fromFather);
    }
}