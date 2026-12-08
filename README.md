# Animalario: Laboratory Mouse Population Manager

A Java console application to manage populations of transgenic laboratory mice. With it you can create a population, add, edit and remove mice, list them sorted by different criteria, see the genetic traits that come from their chromosomes, save or load everything as a CSV file, and simulate how a population could grow over time with a Monte Carlo simulation.

This is the practical project of the course **Algorithms and Data Structures** (Biomedical Engineering, Universidad San Pablo CEU).

**Status:** Complete version (Entrega 2). All the options of the statement work, and there are 82 JUnit tests. See [Current status](#current-status) and [Known limitations and next steps](#known-limitations-and-next-steps).

---

## Table of contents

1. [Overview](#overview)
2. [How to run it](#how-to-run-it)
3. [Current status](#current-status)
4. [Project structure](#project-structure)
5. [Architecture](#architecture)
6. [Class design](#class-design)
7. [Domain model](#domain-model)
8. [Genetic model](#genetic-model)
9. [Data structure](#data-structure)
10. [Sorting](#sorting)
11. [Simulation](#simulation)
12. [User interface](#user-interface)
13. [CSV file format](#csv-file-format)
14. [Error handling](#error-handling)
15. [Design decisions](#design-decisions)
16. [Testing](#testing)
17. [Development history](#development-history)
18. [Known limitations and next steps](#known-limitations-and-next-steps)
19. [Author](#author)

---

## Overview

A company breeds transgenic mice for research laboratories. It needs a simple tool to keep track of the **populations** of mice in its facilities and of the **mice** in each population, and to study how a population could **evolve** over several reproduction cycles.

The program works with **one active population at a time**. The user creates a population or opens one from a file, works with it through a text menu, and saves it to a CSV file. The user can also define a **virtual population** from a size and some percentages, and simulate both kinds of population.

The main goals of the project are:

- Model the problem with Java classes, using **encapsulation** and methods with **one clear job**.
- Choose a **data structure** for each job and understand the **cost** of each operation.
- **Sort** the mice with an algorithm studied in class and know its cost.
- **Validate** every piece of data, so the program never ends up with wrong or inconsistent data.
- Keep the parts of the program **separate**: the domain logic, the simulation, the user interface and the file handling.
- Check the behaviour of the program with **JUnit** tests.
- Document the code with **Javadoc**.

---

## How to run it

- **From IntelliJ:** open the folder `PracticaAnimalarioAED` as a Maven project and run `LabMouses.Main`. To run the tests: right-click the `test` folder → *Run 'All Tests'*.
- **From a terminal**, inside `PracticaAnimalarioAED`:

```
mvn compile
java -cp target/classes LabMouses.Main
mvn test
```

To try it quickly, choose option 1 and write `poblacion_ejemplo.csv` (the program must run from the folder `PracticaAnimalarioAED`).

The project uses **Java 25** and **JUnit 5** (see `pom.xml`).

---

## Current status

| Feature | Status |
|---|---|
| Domain model (`Mouse`, `Population`, `Chromosome`) with validation | Done |
| Text menu with the 13 options (0 to 12) | Done |
| Open, create, save and save as, with an associated file | Done |
| Warning about unsaved changes before Open, Create and Exit | Done |
| A failed or cancelled load never replaces the active population | Done |
| Days in the lab: a multiple of 45 between 45 and 630 | Done |
| CSV files of the Entrega 1 still open (new days are asked if needed) | Done |
| Modify the name, the person in charge and the days of the population | Done |
| Mice stored in a `LinkedHashMap` (search by code in O(1)) | Done |
| List mice sorted by reference, birth date or weight (insertion sort) | Done |
| Virtual mice created with only the sex and the mutations (overloading) | Done |
| Virtual population (`DataPopulation`: NR, M, ME, MP, HE, days) | Done |
| Families: interface `Family` and 4 implementations | Done |
| Monte Carlo simulation with seeds, table per cycle and summary | Done |
| JUnit tests (82 tests) | Done |
| Example CSV file valid in both parts (`poblacion_ejemplo.csv`) | Done |
| CSV quoting for text that contains `;`, quotes or line breaks | Not done (see limitations) |
| Graphical interface with Swing | Planned (see next steps) |

---

## Project structure

```
PracticaAnimalarioAED/
├── pom.xml                       Maven configuration (Java 25, JUnit 5)
├── poblacion_ejemplo.csv         Example population (valid in both parts)
├── src/
│   ├── LabMouses/                Domain model and program control
│   │   ├── Main.java             Menu loop: decides what to do in each option
│   │   ├── Population.java       A population and its mice
│   │   ├── Mouse.java            One mouse and its data (or a virtual mouse)
│   │   ├── Chromosome.java       One sex chromosome (type + mutation)
│   │   ├── DataPopulation.java   Values of a virtual population
│   │   ├── ChromosomeType.java   enum: X, Y
│   │   ├── Sex.java              enum: Male, Female
│   │   └── SortCriterion.java    enum: REFERENCE, BIRTH_DATE, WEIGHT
│   ├── FileManager/              Input and output
│   │   ├── InputKeyboard.java    Reads data from the keyboard
│   │   ├── OutputKeyboard.java   Shows data on the screen
│   │   ├── InputFile.java        Reads a population from a CSV file
│   │   └── OutputFile.java       Writes a population to a CSV file
│   └── Simulation/               Monte Carlo simulation
│       ├── Simulation.java       One repetition: families, litters, cycles, limit
│       ├── Family.java           interface (contract): listTheMouseReproduced
│       ├── RegularFamily.java    Fertile male + one female
│       ├── PolygamousFamily.java Fertile male + two or more females
│       ├── MaleSterilFamily.java Sterile male (20 % another fertile father)
│       ├── FemaleSterilFamily.java All the females sterile (no pups)
│       └── CycleStats.java       Counts of the population after one cycle
└── test/
    ├── LabMouses/                ChromosomeTest, MouseTest, PopulationTest,
    │                             SortTest, DataPopulationTest
    ├── FileManager/              CsvFileTest
    └── Simulation/               FamilyTest, SimulationTest
```

There are three packages:

- **`LabMouses`** has the domain model and `Main`.
- **`FileManager`** has every class that talks with the outside world: the keyboard, the screen and the files.
- **`Simulation`** has the simulation. It does not read or print anything, so it can be run from the tests without the menus (as the statement recommends).

---

## Architecture

The program is divided into **layers**. Each layer has one responsibility and only talks with the layers next to it.

```text
                                  +----------+
                                  |   User   |
                                  +----------+
                                     |    ^
                               types |    | shows
                                     v    |
+------------------------------------------------------------------------------+
|  USER INTERFACE                                         package FileManager  |
|      +-------------------+                        +-------------------+      |
|      |   InputKeyboard   |                        |   OutputKeyboard  |      |
|      +-------------------+                        +-------------------+      |
+------------------------------------------------------------------------------+
                 |                                            ^
                 | values, new objects                        | what to show
                 v                                            |
+------------------------------------------------------------------------------+
|  CONTROL                                                  package LabMouses  |
|                                +------------+                                |
|                                |    Main    |                                |
|                                +------------+                                |
+------------------------------------------------------------------------------+
          |                              |                              |
          | uses                         | simulate                     | open / save
          v                              v                              v
+--------------------+   +---------------------------+   +--------------------------+
|  DOMAIN MODEL      |   |  SIMULATION               |   |  PERSISTENCE             |
|  package LabMouses |   |  package Simulation       |   |  package FileManager     |
|                    |   |                           |   |                          |
|  Population        |<--|  Simulation               |   |  InputFile   OutputFile  |
|   | LinkedHashMap  |   |   |                       |   |      |            |      |
|   v                |   |   v                       |   +------|------------|------+
|  Mouse             |   |  Family (interface)       |          | reads      | writes
|   | 2              |   |   ^  ^  ^  ^              |          v            v
|   v                |   |  RegularFamily ...        |   +--------------------------+
|  Chromosome        |   |  (4 implementations)      |   |     CSV file (UTF-8)     |
|  DataPopulation    |   |  CycleStats               |   +--------------------------+
+--------------------+   +---------------------------+
```

| Layer | Classes | What it does | What it never does |
|---|---|---|---|
| User interface | `InputKeyboard`, `OutputKeyboard` | Reads from the keyboard and writes on the screen | Decide what the program does |
| Control | `Main` | Keeps the program state (active population, file, unsaved changes, last virtual population) and decides what to do in each option | Read the keyboard or print directly |
| Domain model | `Population`, `Mouse`, `Chromosome`, `DataPopulation`, enums | Stores the data and checks that it is valid | Read, print or use files |
| Simulation | `Simulation`, `Family` and its 4 classes, `CycleStats` | Simulates the reproduction and counts the results | Read, print or change the registered population |
| Persistence | `InputFile`, `OutputFile` | Converts a population to CSV text and back | Talk with the user |

Because of this separation:

- The model and the simulation have **no `System.out`** and no `Scanner`. They only throw exceptions when something is wrong.
- `Main` has **no `System.out`** and no `Scanner`. It uses `InputKeyboard` and `OutputKeyboard`.
- The file classes **do not catch** their errors. They pass them to `Main` with `throws`, and `Main` decides what to tell the user.

This is also what will make the planned **Swing interface** easy to add: only the user interface layer needs a new version (see [next steps](#known-limitations-and-next-steps)).

---

## Class design

Each class has a single responsibility:

| Class | Responsibility |
|---|---|
| `Main` | Shows the menu in a loop, keeps the active population, its file, the unsaved changes and the last virtual population, and runs the option chosen by the user. |
| `Population` | Stores the data of a population and its mice. Adds, finds, removes, renames and sorts mice, and never allows two mice with the same code. It can also create a virtual population. |
| `Mouse` | Stores the data of one mouse, checks that every value is valid, and computes if the mouse is sterile or polygamous. It can also be a virtual mouse (only sex and chromosomes). |
| `Chromosome` | Stores the type of a sex chromosome (X or Y) and if it carries a mutation. It is immutable. |
| `DataPopulation` | Stores and checks the values of a virtual population: NR, M, ME, MP, HE and the days. |
| `Sex`, `ChromosomeType`, `SortCriterion` | Enumerations: they limit the possible values. |
| `InputKeyboard` | Reads values from the keyboard and repeats the question when the format is wrong. Builds objects from the answers. |
| `OutputKeyboard` | Shows the menus, the mice, the sorted lists, the simulation table and the messages. |
| `OutputFile` | Converts a population and its mice into CSV lines and writes them to a file. Defines the CSV format. |
| `InputFile` | Reads a CSV file line by line, checks it, and builds the population and its mice. Detects the days of the Entrega 1. |
| `Simulation` | Runs one repetition: forms the families, adds the litters, controls maturity and the safety limit, and keeps the counts of each cycle. Also runs several repetitions with consecutive seeds. |
| `Family` | Interface: the contract `listTheMouseReproduced` that every kind of family must fulfil. |
| `RegularFamily`, `PolygamousFamily`, `MaleSterilFamily`, `FemaleSterilFamily` | The four kinds of family of the statement, each one with its own reproduction rule. |
| `CycleStats` | Counts the mice of a simulated population at the end of a cycle. |

---

## Domain model

### Population

| Field | Type | Rule |
|---|---|---|
| `name` | `String` | Not empty |
| `responsible` | `String` | Not empty (the person in charge) |
| `daysInLab` | `int` | A multiple of 45 between 45 and 630 (1 to 14 cycles) |
| `mice` | `LinkedHashMap<String, Mouse>` | Can be empty. Two mice can never have the same reference code |

The name, the person in charge and the days are checked in the constructor and in the **setters** (option 10), with the same private `validate...` methods. If a value is wrong, nothing is changed. The days rule is written only once, in `Population.isValidDays`, and it is also used by `DataPopulation` and `InputFile`.

`Population` has two constructors (**overloading**):

- `Population(name, responsible, daysInLab)`: a registered population, empty at the start.
- `Population(DataPopulation data, Random random)`: a **virtual population**. It calls the first constructor with `this(...)` and then creates the NR virtual mice with the probabilities of `data`.

### Mouse

| Field | Type | Rule |
|---|---|---|
| `mouseId` | `String` | Not empty. Unique inside its population |
| `birthDate` | `LocalDate` | Not null. Format `YYYY-MM-DD` |
| `weight` | `int` | Positive, in grams |
| `sex` | `Sex` | `Male` or `Female` |
| `temperature` | `float` | Between 30.0 and 45.0 °C |
| `observations` | `String` | Free text, can be empty |
| `cr1`, `cr2` | `Chromosome` | The two sex chromosomes (see [Genetic model](#genetic-model)) |

All the rules are checked in the constructor and in the setters, using private `validate...` methods. If a value is wrong, the method throws `IllegalArgumentException` and **the object is not changed**.

### DataPopulation

| Field | Meaning | Rule |
|---|---|---|
| `numMice` (NR) | Initial number of mice | 1 to 200 |
| `malePercent` (M) | Probability (%) of being a male | 0 to 100 |
| `maleSterilePercent` (ME) | Probability (%) that the X of a male is mutated | 0 to 100 |
| `malePolygamyPercent` (MP) | Probability (%) that the Y of a male is mutated | 0 to 100 |
| `femaleSterilePercent` (HE) | Probability (%) that **each** X of a female is mutated | 0 to 100 |
| `days` | Days to simulate | Multiple of 45 between 45 and 630 |

**Why a separate class:** `DataPopulation` only keeps the *values* of the scenario, while `Population` keeps *mice*. With the same `DataPopulation`, each repetition of the simulation creates its own virtual population with its own seed. The last `DataPopulation` stays in `Main`, so it can be simulated again; it is not saved in the CSV (the statement does not ask for it).

---

## Genetic model

This is a simplified model for teaching. It is not a complete description of real biology.

| | Chromosomes | Sterile when... | Polygamous when... |
|---|---|---|---|
| **Male** | X + Y | its X is mutated | its Y is mutated |
| **Female** | X + X | **both** X are mutated | never |

- `cr1` is always an X chromosome. `cr2` is a Y for a male and an X for a female.
- **Sterility and polygamy are not stored.** They are calculated every time by `isSterile()` and `isPolygamous()` from the chromosomes, so they can never contradict them.
- Impossible combinations are rejected by the constructor of `Mouse`.
- When the user creates a mouse, the program **does not ask for the type** of the chromosomes. It decides the type from the sex and only asks if each one is mutated.

### Virtual mice (overloading)

The statement asks to create mice "only with the sex and the mutations". `Mouse` has two more constructors for this:

- `Mouse(Sex sex, boolean mutationX1, boolean mutation2)`: decides the type of the chromosomes from the sex (XY or XX) and calls the next one with `this(...)`.
- `Mouse(Sex sex, Chromosome cr1, Chromosome cr2)`: used for the pups, which receive the chromosomes inherited from their parents.

A virtual mouse has no birth date, weight or temperature (the statement says that simulated mice do not need them), and it gets an automatic code `V1`, `V2`... from a `static` counter, so two virtual mice never have the same code. Sterility and polygamy are calculated with **the same methods** as for the registered mice: the genetic rules are not written twice.

---

## Data structure

### Registered mice: `LinkedHashMap<String, Mouse>`

In the Entrega 1 the mice were stored in a fixed-size array (`Mouse[10000]` and a counter) with a sequential search. In the Entrega 2 they are stored in a **`LinkedHashMap`**: the key is the reference code and the value is the mouse.

```java
private final Map<String, Mouse> mice = new LinkedHashMap<>();
```

### Why this structure

The decision follows the questions of Unit 6 to choose a data structure:

1. **Is each element found by a key?** Yes. Every option of the menu (delete, modify, show) looks for a mouse by its **reference code**, and the code is unique. So the right structure is a **`Map`**, with the code as the key.
2. **Which `Map`?**
   - **`HashMap`:** finds, adds and removes in O(1), but it does not keep any order. The mice would be listed and saved in the CSV in a random-looking order, and the simulation of the registered population would not always start from the same order, so the same seed could give different results.
   - **`TreeMap`:** keeps the codes sorted, but every operation costs O(log n). That order is not enough anyway, because the list must also be sorted by birth date and by weight, so a sort is needed in any case.
   - **`LinkedHashMap`:** the same O(1) as `HashMap`, and it also keeps the **order of insertion**. The CSV is saved in the same order it was read, and the simulation can be repeated with a seed. **This is the one chosen.**
3. **Why not an array or an `ArrayList`?** Finding a mouse by its code would still mean going through the mice one by one (O(n)), and they do not stop two mice from having the same code.

The key is a `String`, which already has correct `equals` and `hashCode` and is immutable, so `Mouse` does not need to override them (`Mouse` is only the value). Because the code of a mouse can change (option 6), `changeMouseId` removes the mouse with the old key and puts it again with the new key.

Because the map is `private` and only used inside `Population`, the change from the array only affected `Population`: the rest of the program uses the same public methods. Also, there is no fixed maximum size any more.

### Cost of each operation

`n` is the number of mice in the population.

| Operation | Method | Array (Entrega 1) | `LinkedHashMap` (Entrega 2) |
|---|---|---|---|
| Find a mouse by code | `getMouse` | O(n) | O(1) on average (`get`) |
| Add a mouse (checking the code is free) | `addMouse` | O(n) | O(1) on average (`containsKey` + `put`) |
| Remove a mouse | `deleteMouse` | O(n) | O(1) on average (`remove`) |
| Change a code | `changeMouseId` | O(n) | O(1) on average (`remove` + `put`) |
| List the codes / the mice | `getIds`, `getMousePopulation` | O(n) | O(n) |
| Sort the mice | `getMiceSortedBy` | — | O(n²) worst case (see [Sorting](#sorting)) |

### Other structures used

| Where | Structure | Why |
|---|---|---|
| Simulation: adults, young, available males and females | `ArrayList<Mouse>` | The mice are chosen by a **random position**: `get(i)` is O(1) in an `ArrayList` (O(n) in a `LinkedList`). There is no search by key, so a map is not needed. |
| Litter tables of each family | `int[]` constants | Fixed size, known in advance, with primitive values. |
| Results of the repetitions | `ArrayList<Simulation>` and `ArrayList<CycleStats>` | They are only added at the end and read in order. |

---

## Sorting

Option 4 asks the user how to sort the list:

| Criterion | Order | Tie |
|---|---|---|
| `REFERENCE` | Code, A to Z | — |
| `BIRTH_DATE` | Oldest first | Code, A to Z |
| `WEIGHT` | Heaviest first | Code, A to Z |

Each line shows the code and, when it is the criterion, the birth date or the weight. If the population is empty, the program says so.

### The algorithm: insertion sort

`Population.getMiceSortedBy` copies the mice into an array and sorts the **copy** with the **insertion sort** of Unit 5, so the map is never changed:

```java
Mouse[] v = getMousePopulation();            // copy: the map is not changed
for (int i = 1; i < v.length; i++) {         // insertion sort
    Mouse x = v[i];
    int j = i - 1;
    while (j >= 0 && compare(v[j], x, criterion) > 0) {
        v[j + 1] = v[j];
        j--;
    }
    v[j + 1] = x;
}
```

A private method `compare(a, b, criterion)` returns a negative number if `a` goes before `b`, positive if it goes after, and 0 if they are equal. It first compares by the chosen criterion and, if they are equal (or if the criterion is the reference), by the code. For the weight it compares `b` with `a` instead of `a` with `b`, so the order is from heaviest to lightest. One single `compare` serves the three criteria, and the tie rule is written only once.

### Why insertion sort

Several options were considered:

| Option | Cost | Stable | Why not / why |
|---|---|---|---|
| Bubble sort, selection sort (Unit 5) | O(n²) always, even if the data is sorted | Selection is not | Always slow, and selection can change the order of equal elements |
| Quicksort (Unit 5) | O(n log n) average, **O(n²) worst case** | No | Not stable, recursive and harder to follow |
| `List.sort` with a `Comparator` (TimSort) | O(n log n) guaranteed | Yes | Good, but the algorithm is hidden inside the library |
| Keep the mice in a `TreeMap` | O(log n) per operation | — | Only sorts by code, and the list must also be sorted by date and weight |
| **Insertion sort (chosen)** | **O(n²) worst case, O(n) if almost sorted** | **Yes** | See below |

- It is an algorithm of the course, **written by hand**, so it is clear how the mice are sorted.
- It is **stable**.
- A registered population is small (the mice are typed by hand or read from a CSV), so the difference with O(n log n) is not noticeable. When the data is almost sorted it is very fast (O(n)).
- If the population were very large (thousands of mice), `List.sort` (TimSort, O(n log n)) with the same `compare` would be the better choice.

**Search vs sort:** finding one mouse by its code costs **O(1)** in the map. Sorting is a different operation, done only when the user lists the mice, on a copy. A sorted structure is not needed to find a mouse.

---

## Simulation

The simulation studies how a population could grow in a number of cycles of 45 days. It is a simplified model for teaching, not a real estimation.

### Starting point

- **Registered population (option 12 → 1):** the mice of the active population.
- **Virtual population (option 11, then 12 → 2):** each repetition creates its own population with `new Population(dataPopulation, random)`. For each mouse, `random.nextInt(100) < M` decides if it is a male; a male gets each mutation independently (ME and MP), and a female gets the mutation in each X separately (HE). The percentages are probabilities, not exact proportions: with M = 60 and 10 mice there are not always 6 males.

In both cases `Simulation.run` makes **working copies** of the mice (`new Mouse(sex, cr1, cr2)`), so the registered population and its CSV are never changed. All the initial mice are adults. The number of cycles is `days / 45`.

### One cycle

```text
for each cycle 1..n:
    groups   = formGroups(adult males, adult females)
    families = createFamily(...) for each group          (one of the 4 kinds of Family)
    newborns = family.listTheMouseReproduced(random) for each family
    if total + newborns > 20000: stop (truncated), the litter is not added
    adults += young; young = newborns; save the counts of the cycle
```

**1. Forming the families (`formGroups`).** While there is a free male and a free female, a random male takes a random female. If the male is polygamous, a number 0-9 is drawn: with less than 5 the family closes; otherwise another female joins (if any is left) and it repeats. The chosen mice are **removed from the lists** (selection without replacement), so a mouse is in one family at most. `takeRandom` removes a random element in O(1): it moves the last element into the free position, the same idea as the delete of the array in the Entrega 1.

**2. Kind of family (`createFamily`)**, in this order:

| Class | When | Pups of each fertile female |
|---|---|---|
| `FemaleSterilFamily` | all the females are sterile | none |
| `MaleSterilFamily` | sterile male | 20 %: another adult fertile male, chosen at random, is the father, 2-6 pups; otherwise 0 |
| `PolygamousFamily` | fertile male, two or more females | 2-8 pups each (a sterile female has 0) |
| `RegularFamily` | fertile male, one female | 2-9 pups |

The order matters: if all the females are sterile, nobody reproduces whatever the male.

**3. Litters.** Each family keeps its own litter table as two constant arrays (`SIZES` and `PERCENTS`). `Simulation.litterSize` draws a number from 0 to 99 and adds the percentages until the sum is bigger than the number; this gives each size with exactly the probability of the table. `Simulation.litter` creates that number of pups.

**4. Inheritance (`Simulation.makePup`).** 50 % the X or the Y of the father, 50 % one of the two X of the mother. If the father gives his X, the pup is a female (XX); if he gives his Y, a male (XY). The chromosomes keep their mutations, and no new mutations appear.

**5. Maturity, with two lists.** `adults` can reproduce; `young` were born in the previous cycle and cannot yet. At the end of each cycle, the young become adults and the newborns become the young. So a mouse born in cycle k reproduces from cycle k + 2, as the statement says, without storing the birth cycle in each mouse.

**6. Safety limit.** If the population plus the new litter would be more than 20 000 individuals, the repetition stops, the litter is **not** added, and the repetition is marked as truncated.

### Why an interface `Family` with four classes

The four kinds of family do the same thing (produce the pups of a cycle) but **each one with a different rule**. The interface `Family` is only the **contract**: it has one method, `listTheMouseReproduced(Random)`, and no implementation. Each class fulfils it with its own rule (`@Override`), and the simulation only works with variables of type `Family`: Java runs the method of the real class (**polymorphism**). Adding a new kind of family would not change the simulation loop.

What the families have in common (drawing the litter size and creating the pups) is written **only once**, in the static methods `litter`, `litterSize` and `makePup` of `Simulation`, which is the class that directs the reproduction. They were not put in the interface, so that the interface stays a pure contract, as in the UML of the course.

### Seeds and repetitions

All the random decisions of a repetition use **one `Random`**, received from outside (injectable). Repetition `i` uses the seed `firstSeed + i` (`Simulation.repeat`, overloaded for a registered or a virtual population), so **the same seed always gives the same result**. Each simulation creates a **new list** of results, so the results of a previous simulation are never mixed with the new ones.

### Results

For the first repetition, a table with one row per cycle (0 = start):

- total number of individuals (also the young ones);
- males and females, with their percentage over the total;
- among the males, three exclusive groups: **sterile**, **fertile polygamous** and **fertile normal** (a male with both mutations counts only as sterile), with their percentage over the males;
- among the females: **no mutated X**, **one mutated X** and **two mutated X** (sterile), with their percentage over the females.

When there are no males or no females, 0 % is shown and the row says `(no males)` or `(no females)`. Then a summary: the final size of every repetition, how many finished and how many were truncated, and the **average, minimum and maximum** final size of the finished ones. Truncated repetitions are not used in the summary; if none finished, the program says it. The columns are separated with tabs.

---

## User interface

### Main menu

```
LAB MOUSES MENU
Active population: Plantilla Atleti, 13 mice (file: poblacion_ejemplo.csv)
0. Exit
1. Open population
2. Create population
3. Add mouse
4. List mice
5. Delete mouse
6. Modify mouse
7. Show mouse
8. Save
9. Save as
10. Modify population data
11. Configure virtual population
12. Run Simulation
```

| Option | What it does |
|---|---|
| 0. Exit | Ends the program. If there are unsaved changes, it asks first. |
| 1. Open population | Asks for a file and loads it. If the file is wrong, the active population does not change. If it is a file of the Entrega 1 with days that are not valid now, it asks for new days first. |
| 2. Create population | Asks for the name, the person in charge and the days, and creates an empty population. |
| 3. Add mouse | Asks for all the data of a mouse and adds it. It is rejected if a value is wrong or the code is already used. |
| 4. List mice | Asks for the criterion (reference, birth date or weight) and shows the mice sorted. |
| 5. Delete mouse | Asks for a code and removes that mouse. |
| 6. Modify mouse | Asks for a code and opens a submenu. |
| 7. Show mouse | Shows all the data of a mouse, its mutations and if it is sterile or polygamous. |
| 8. Save | Saves to the associated file. If there is none yet, it works like Save as. |
| 9. Save as | Asks for a file name and saves there. If the file exists, it asks before overwriting it. |
| 10. Modify population data | Submenu to change the name, the person in charge or the days. |
| 11. Configure virtual population | Asks for NR, M, ME, MP, HE and the days. They stay in memory to simulate them again. |
| 12. Run Simulation | Asks for the source (registered or virtual population), the number of repetitions (1-100) and the first seed, and shows the results. |

Options 0, 1 and 2 warn the user if there are **unsaved changes**: `Main` keeps a `boolean modified`, set to `true` after every change and to `false` after opening or saving.

### Reading from the keyboard

`InputKeyboard` always reads a **whole line** with `Scanner.nextLine()` and then converts it. If the format is wrong, it **asks the same question again**, so a typo in one field does not make the user lose all the data of a mouse. The **format** is checked here; the **rules** (for example, a temperature between 30 and 45) are checked by the model.

---

## CSV file format

Each population is saved in its own CSV file: encoding **UTF-8**, fields separated by **`;`**, dates as `YYYY-MM-DD`, decimals with a **dot**, mutations as `true` or `false`. Every line has **13 columns**: `tipo`, `nombrePoblacion`, `responsable`, `dias`, `codigo`, `fechaNacimiento`, `peso`, `sexo`, `temperatura`, `observaciones`, `mutacionX1`, `mutacionX2`, `mutacionY`. The fields that do not apply are empty (`mutacionX2` for a male, `mutacionY` for a female).

### Example

`PracticaAnimalarioAED/poblacion_ejemplo.csv` stores the squad of Atlético de Madrid as a population of mice, with its coach as the person in charge. It has **45 days**, which is valid in both parts of the project, and 13 mice, with males and females and every combination of mutations:

```
tipo;nombrePoblacion;responsable;dias;codigo;fechaNacimiento;peso;sexo;temperatura;observaciones;mutacionX1;mutacionX2;mutacionY
POBLACION;Plantilla Atleti;Diego Simeone;45;;;;;;;;;
RATON;;;;JAN-OBLAK;1993-01-07;87;MACHO;36.8;sano;false;;true
RATON;;;;ANTOINE-GRIEZMANN;1991-03-21;73;MACHO;37.0;ok;true;;false
...
RATON;;;;HEMBRA-01;2025-03-02;28;HEMBRA;37.1;sana;false;false;
RATON;;;;HEMBRA-04;2025-05-21;26;HEMBRA;37.4;esteril;true;true;
```

### Reading a file

- The file is read with `while ((line = br.readLine()) != null)`.
- **`splitCSV`** divides a line into its 13 fields character by character. It does not use `line.split(";")`, because `split` removes the empty fields at the end of a line.
- **`populationFromCSV`** and **`mouseFromCSV`** convert the fields and create the objects. The constructors check all the rules, so a file edited by hand cannot create invalid data.
- **`readBoolean`** only accepts `true` or `false` (`Boolean.parseBoolean` would read a typo like `ture` as `false` without any warning).

If **any** line is wrong, the method throws an exception and **does not return a population**.

### Files of the Entrega 1

The format is the same as in the Entrega 1, so the old files can still be opened. If a file has days that were valid then (1-269) but are not valid now (for example 30):

1. `Main` reads only the days of the file (`InputFile.readDays`) and checks them with `InputFile.isOldDays`.
2. It asks for new days (`InputKeyboard.readNewDays`). With 0, the load is **cancelled** and the active population does not change.
3. With valid days, it loads the file with the overload `getPopulationFromFile(file, newDays)`, which uses the new days instead of the old ones.
4. **The file is not changed** until the user saves. The population is marked as modified, so the program warns before exiting.

**Why this way:** `InputFile` must not talk with the user (it is the persistence layer), so it cannot ask for the days itself. `Main`, which is the layer that talks with the user, asks first and then passes the answer to `InputFile`.

---

## Error handling

| Exception | Who throws it | Meaning |
|---|---|---|
| `IllegalArgumentException` | Constructors and setters of the model, `Population`, `DataPopulation`, `InputFile` | A value or a line of a file is not valid |
| `NumberFormatException` | `Integer.parseInt`, `Float.parseFloat` | A text is not a number. It is a subclass of `IllegalArgumentException`, so it is handled in the same place |
| `FileNotFoundException` | `FileReader` | The file to open does not exist |
| `IOException` | `FileReader`, `FileWriter` | Any other problem reading or writing a file |

The rules:

1. **The model throws, it never prints.**
2. **The file classes declare `throws IOException`** and do not catch it.
3. **`Main` catches** the exceptions and shows the message with `OutputKeyboard`.
4. **Specific exceptions are caught, never `Exception`**, so programming errors are not hidden.
5. **The child exception goes before its parent** (`FileNotFoundException` before `IOException`).

### A failed or cancelled load never replaces the active population

```java
Population loaded = InputFile.getPopulationFromFile(file, newDays);
population = loaded;      // only runs if the whole file was correct
currentFile = file;
```

If the file has any error, `getPopulationFromFile` throws an exception and the next lines never run. If the user cancels the new days, the method returns before loading. In both cases the population that was active before stays exactly as it was.

---

## Design decisions

### Utility classes with static methods

`InputKeyboard`, `OutputKeyboard`, `InputFile` and `OutputFile` have only `static` methods and no attributes (except the `Scanner` and the constants). They do a job but do not store data, so there is no reason to create objects of them.

### One `Scanner` for the whole program

`InputKeyboard` has one `static final Scanner`. It is **never closed**, because closing it would also close `System.in`.

### Rules in one place

The rules of the data are checked **only** in the constructors and setters of the model. `InputKeyboard` and `InputFile` only check the **format**. The days rule is in `Population.isValidDays` and is reused by `DataPopulation` and `InputFile`.

### Overloading instead of new classes

The statement asks for virtual mice and virtual populations "using overloading". Instead of creating new classes, `Mouse` and `Population` have **overloaded constructors**, and the genetic rules and validations are reused. The same idea is used in `InputFile.getPopulationFromFile` (with or without new days) and `Simulation.repeat` (registered or virtual population).

### Changing final attributes: `replaceMouse`

`birthDate`, `sex`, `cr1` and `cr2` are `final`. To change them, `Main` creates a **new** `Mouse` with the new values (which checks them) and only then replaces the old one. If the new mouse is not valid, the old one stays in the population.

### Changing the reference code

`Mouse.setMouseId` is **package-private**: a mouse cannot check by itself if a code is already used by another mouse. The code is changed with `Population.changeMouseId`, which checks that the new code is free and updates the key of the map.

### The associated file: Save and Save as

`Main` keeps a `File currentFile`: the file the population was opened from or last saved to (`null` if never saved). **Save** uses it without asking; **Save as** always asks, and the new file becomes `currentFile`. Both call `writeTo(File)`.

### Readable code

The code uses `if`/`else` instead of the ternary operator, and the simulation table is built by joining texts with tabs instead of format strings, so every line can be read and explained step by step.

### The delimiter: a `char` and a `String`

`OutputFile` defines `char DELIMITER = ';'` (one single character, compared directly in `splitCSV`) and `String SEP`, calculated from it, to join texts with `+` (a `char` added to a number would be added as a number).

---

## Testing

The project is tested with **JUnit 5**. There are **82 tests**:

| Test class | Tests | What is checked |
|---|---|---|
| `ChromosomeTest` | 3 | The constructor stores the type and the mutation, and rejects a null type |
| `MouseTest` | 29 | Valid and invalid data (code, date, weight, sex, chromosomes, temperature limits), impossible chromosome combinations, and sterility and polygamy for every case |
| `PopulationTest` | 23 | Limits of the days (multiple of 45), setters, adding, finding, removing and changing codes, many mice, empty populations |
| `SortTest` | 5 | The three criteria, the ties by code, that sorting does not change the population, and an empty population |
| `DataPopulationTest` | 5 | Invalid values, the virtual population has NR virtual mice, extreme percentages (0 and 100), same seed same mice |
| `CsvFileTest` | 6 | Save and load with and without mice, the example file, wrong files, a file that does not exist, and a file of the Entrega 1 with old days |
| `FamilyTest` | 4 | Inheritance of the chromosomes, litter of a regular family, sterile male without fertile males, all the females sterile |
| `SimulationTest` | 7 | No mouse in two families, kind of each family, maturity (k + 2), same seed same result, safety limit of 20 000, the registered population is not changed, consecutive seeds in the repetitions |

The tests check the **limits** of each rule and the **special cases** of the statement (one sex, sterile mice, no reproducers, empty population, growth limit). The simulation tests use a fixed seed, so their results are always the same.

Run them with `mvn test` or from IntelliJ.

---

## Development history

The project was built step by step, with small commits. The main stages were:

1. **Domain model.** `Mouse`, `Population`, `Chromosome` and the enums, with their validation and JUnit tests.
2. **First version of `Main`.** Menu with add, list, delete, modify and show. Sequential search, first with a sentinel and then without it.
3. **Study of Java I/O.** Small experiments with streams, buffers, `BufferedReader` and `Scanner`.
4. **`OutputKeyboard` and `InputKeyboard`.** All the messages and keyboard readings moved out of `Main`.
5. **Saving and opening.** `OutputFile` and `InputFile`, step by step, and the Open, Save and Save as options.
6. **Clean-up.** `Population` no longer prints messages, and `Main` catches only specific exceptions.
7. **End of the Entrega 1.** Warning about unsaved changes and tests for the CSV files.
8. **Entrega 2, management.** New days rule, option 10 (setters), `LinkedHashMap` instead of the array, sorted list with insertion sort.
9. **Entrega 2, simulation.** Virtual mice (overloading), `DataPopulation` and the virtual population, the interface `Family` and its four classes, the class `Simulation` (families, litters, maturity, limit), the repetitions and the table of results.
10. **Compatibility.** Files of the Entrega 1 with old days.

---

## Known limitations and next steps

### Known limitations

- **CSV quoting.** A text that contains `;` (in the name, the person in charge, a code or the observations), quotes or a line break is written as it is, so the file could not be opened again. Until quoting is added, those texts should not contain `;`.
- **Error messages for files.** The messages say what is wrong but not in which line. An empty line in the file, or the invisible character (BOM) that Excel adds when it saves a UTF-8 file, makes the file be rejected.
- **Temperature `NaN`.** The text `NaN` is accepted as a temperature, because any comparison with `NaN` is `false`. The check should also use `Float.isNaN`.
- **Old files with a wrong mouse.** When a file of the Entrega 1 has old days, the new days are asked before the mice are read. If the file also has a wrong mouse, the user is asked for the days and then gets the error (the active population does not change).
- **Virtual mice** have no birth date, weight or temperature, as the statement allows. They only exist inside the simulation and cannot be listed or saved.
- **The simulation table** uses tabs to separate the columns. With very large numbers a column can move a little.
- **The model** has no deaths or food limits (it is the model of the statement), so with many fertile mice and many cycles the population usually reaches the safety limit of 20 000.

### Next steps: graphical interface with Swing

In a future version I will add a **graphical interface with Swing**, with windows to manage the population, forms to add and modify mice, a table for the sorted list and a view of the results of the simulation. It is **optional** for the evaluation of the course (it gives no extra mark), but it is a good way to learn **event-driven programming**.

The current architecture is prepared for it: the model and the simulation never read or print anything, so the Swing interface would only replace the user interface layer (`InputKeyboard`, `OutputKeyboard` and the menu loop of `Main`), without changing `Population`, `Mouse`, `Simulation` or the file classes.

---

## Author

**Alex Martínez Fernández**, Biomedical Engineering student, Universidad San Pablo CEU.

GitHub: [alex-martinez-fernandez](https://github.com/alex-martinez-fernandez)

Academic project for the course Algorithms and Data Structures. The genetic and reproduction models are simplified for teaching.
