# Animalario: Laboratory Mouse Population Manager

A Java console application to manage populations of transgenic laboratory mice. With it you can create a population, add, edit and remove mice, see the genetic traits that come from their chromosomes, and save or load everything as a CSV file.

This is the practical project of the course **Algorithms and Data Structures** (Biomedical Engineering, Universidad San Pablo CEU).

**Status:** Milestone 1, in progress. See [Current status](#current-status) for what is finished and what is still missing.

---

## Table of contents

1. [Overview](#overview)
2. [Current status](#current-status)
3. [Project structure](#project-structure)
4. [Architecture](#architecture)
5. [Class design](#class-design)
6. [Domain model](#domain-model)
7. [Genetic model](#genetic-model)
8. [Data structure](#data-structure)
9. [User interface](#user-interface)
10. [CSV file format](#csv-file-format)
11. [Error handling](#error-handling)
12. [Design decisions](#design-decisions)
13. [Testing](#testing)
14. [Development history](#development-history)
15. [Known limitations and next steps](#known-limitations-and-next-steps)
16. [Author](#author)
---

## Overview

A company breeds transgenic mice for research laboratories. It needs a simple tool to keep track of the **populations** of mice in its facilities and of the **mice** in each population.

The program works with **one active population at a time**. The user creates a population or opens one from a file, works with it through a text menu, and saves it to a CSV file.

The main goals of the project are:

- Model the problem with Java classes, using **encapsulation** and methods with **one clear job**.
- Store the mice in a data structure and understand the **cost** of each operation.
- **Validate** every piece of data, so the program never ends up with wrong or inconsistent data.
- Keep three parts of the program **separate**: the domain logic, the user interface and the file handling.
- Check the behaviour of the model with **JUnit** tests.
- Document the code with **Javadoc**.

---

## Current status

| Feature | Status |
|---|---|
| Domain model (`Mouse`, `Population`, `Chromosome`) with validation | Done |
| Text menu with the 10 options | Done |
| Keyboard input that asks again when the format is wrong | Done |
| Save a population (header, `POBLACION` row and `RATON` rows) | Done |
| Save and Save as, with an associated file | Done |
| Open a population from a CSV file, with full validation | Done |
| A failed load never replaces the active population | Done |
| JUnit tests for the domain model (54 tests) | Done |
| Example CSV file (`poblacion_ejemplo.csv`) | Done |
| Warning about unsaved changes before Open, Create and Exit | Not yet |
| CSV quoting for text that contains `;`, quotes or line breaks | Not yet |
| Line number in the error messages when a file is wrong | Not yet |
| Tests for the file classes | Not yet |

---

## Project structure

```
PracticaAnimalarioAED/
├── pom.xml                      Maven configuration (Java 25, JUnit 5)
├── src/
│   ├── LabMouses/               Domain model and program control
│   │   ├── Main.java            Menu loop: decides what to do in each option
│   │   ├── Population.java      A population and its mice
│   │   ├── Mouse.java           One mouse and its data
│   │   ├── Chromosome.java      One sex chromosome (type + mutation)
│   │   ├── ChromosomeType.java  enum: X, Y
│   │   └── Sex.java             enum: Male, Female
│   └── FileManager/             Input and output
│       ├── InputKeyboard.java   Reads data from the keyboard
│       ├── OutputKeyboard.java  Shows data on the screen
│       ├── InputFile.java       Reads a population from a CSV file
│       └── OutputFile.java      Writes a population to a CSV file
└── test/
    └── LabMouses/               JUnit 5 tests of the model
        ├── ChromosomeTest.java
        ├── MouseTest.java
        └── PopulationTest.java
```

There are two packages:

- **`LabMouses`** has the domain model and `Main`.
- **`FileManager`** has every class that talks with the outside world: the keyboard, the screen and the files.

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
|                                                                              |
|      +-------------------+                        +-------------------+      |
|      |   InputKeyboard   |                        |   OutputKeyboard  |      |
|      +-------------------+                        +-------------------+      |
+------------------------------------------------------------------------------+
                 |                                            ^
                 | values, new objects                        | what to show
                 v                                            |
+------------------------------------------------------------------------------+
|  CONTROL                                                  package LabMouses  |
|                                                                              |
|                                +------------+                                |
|                                |    Main    |                                |
|                                +------------+                                |
+------------------------------------------------------------------------------+
                 |                                           |
                 | uses                                      | open / save
                 v                                           v
+--------------------------------------+  +------------------------------------+
|  DOMAIN MODEL     package LabMouses  |  |  PERSISTENCE  package FileManager  |
|                                      |  |                                    |
|  +------------+                      |  |   +-------------+  +-------------+ |
|  | Population |                      |  |   |  InputFile  |  |  OutputFile | |
|  +------------+                      |  |   +-------------+  +-------------+ |
|        | 0..10000                    |  |                                    |
|        v                             |  +----------+----------------+--------+
|  +------------+   +-----+            |             | reads          | writes
|  |   Mouse    |-->| Sex |            |             v                v
|  +------------+   +-----+            |  +------------------------------------+
|        | 2                           |  |          CSV file (UTF-8)          |
|        v                             |  +------------------------------------+
|  +------------+   +----------------+ |
|  | Chromosome |-->| ChromosomeType | |
|  +------------+   +----------------+ |
|                                      |
+--------------------------------------+
```

| Layer | Classes | What it does | What it never does |
|---|---|---|---|
| User interface | `InputKeyboard`, `OutputKeyboard` | Reads from the keyboard and writes on the screen | Decide what the program does |
| Control | `Main` | Keeps the program state (active population and file) and decides what to do in each menu option | Read the keyboard or print directly |
| Domain model | `Population`, `Mouse`, `Chromosome`, `Sex`, `ChromosomeType` | Stores the data and checks that it is valid | Read, print or use files |
| Persistence | `InputFile`, `OutputFile` | Converts a population to CSV text and back | Talk with the user |

Because of this separation:

- The model classes have **no `System.out`** and no `Scanner`. They only throw exceptions when something is wrong.
- `Main` has **no `System.out`** and no `Scanner`. It uses `InputKeyboard` and `OutputKeyboard`.
- The file classes **do not catch** their errors. They pass them to `Main` with `throws`, and `Main` decides what to tell the user.

If one day the program had a window instead of a console, only `InputKeyboard` and `OutputKeyboard` would need to change.

---

## Class design

The program has eight classes and two enumerations. Each one has a single responsibility:

| Class | Responsibility |
|---|---|
| `Main` | Shows the menu in a loop, keeps the active population and its file, and runs the option chosen by the user. |
| `Population` | Stores the data of a population and its mice. Adds, finds, removes and renames mice, and never allows two mice with the same code. |
| `Mouse` | Stores the data of one mouse, checks that every value is valid, and computes if the mouse is sterile or polygamous. |
| `Chromosome` | Stores the type of a sex chromosome (X or Y) and if it carries a mutation. It is immutable. |
| `Sex`, `ChromosomeType` | Enumerations: they limit the possible values to `Male`/`Female` and `X`/`Y`. |
| `InputKeyboard` | Reads values from the keyboard and repeats the question when the format is wrong. Builds `Chromosome`, `Mouse` and `Population` objects from the answers. |
| `OutputKeyboard` | Shows the menus, the list of codes, the data of a mouse and the messages. |
| `OutputFile` | Converts a population and its mice into CSV lines and writes them to a file. Defines the CSV format (delimiter, header, number of columns). |
| `InputFile` | Reads a CSV file line by line, checks it, and builds the population and its mice. |

---

## Domain model

### Population

| Field | Type | Rule |
|---|---|---|
| `name` | `String` | Not empty |
| `responsible` | `String` | Not empty (the person in charge) |
| `daysInLab` | `int` | Between 1 and 269, both included |
| `mice` | `Mouse[]` | Can be empty. Two mice can never have the same reference code |

The name, the person in charge and the days are checked in the constructor. They have **getters but no setters**, so after the population is created nobody can put a wrong value in them.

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

`birthDate`, `sex`, `cr1` and `cr2` are `final`. To change them, the program creates a new `Mouse` with the new values and replaces the old one (see [Design decisions](#design-decisions)).

---

## Genetic model

This is a simplified model for teaching. It is not a complete description of real biology.

| | Chromosomes | Sterile when... | Polygamous when... |
|---|---|---|---|
| **Male** | X + Y | its X is mutated | its Y is mutated |
| **Female** | X + X | **both** X are mutated | never |

- `cr1` is always an X chromosome. `cr2` is a Y for a male and an X for a female.
- **Sterility and polygamy are not stored.** They are calculated every time by `isSterile()` and `isPolygamous()` from the chromosomes. Because of this, they can never contradict the chromosomes.
- Impossible combinations (a female with a Y, a male with two X, a first chromosome that is not X) are rejected by the constructor of `Mouse`.
- When the user creates a mouse, the program **does not ask for the type** of the chromosomes. It decides the type from the sex and only asks if each one is mutated. So the user cannot even try an impossible combination.

---

## Data structure

The mice of a population are stored in a **fixed-size array** and a **counter**:

```java
private Mouse[] mice = new Mouse[MAX_MOUSES];   // MAX_MOUSES = 10000
private int numMouses = 0;                       // how many positions are used
```

The mice always occupy the positions `0` to `numMouses - 1`, with no empty positions in the middle.

### Cost of each operation

`n` is the number of mice in the population.

| Operation | Method | How it works | Cost |
|---|---|---|---|
| Find a mouse by code | `findMouse` | Sequential search from position 0 | O(n) |
| Add a mouse | `addMouse` | Checks that the code is not used (search), then puts the mouse at position `numMouses` | O(n) |
| Remove a mouse | `deleteMouse` | Finds it, moves the **last** mouse into its position and clears the last position | O(n) search + O(1) move |
| Change a code | `changeMouseId` | Finds the mouse and checks that the new code is free | O(n) |
| List the codes | `getIds` | Copies the codes into a new array | O(n) |
| Get all the mice | `getMousePopulation` | Copies the mice into a new array of exactly `n` positions | O(n) |

### Why this structure

- It only uses arrays, which are the structures we have studied at this point of the course.
- To remove a mouse, the last mouse moves into the free position instead of moving all the mice one position back. This makes the move O(1). The order of the mice can change, but the order does not matter in this program.
- The search is sequential **without a sentinel**. A version with a sentinel was tried (see the commit history), but for the small number of mice in a population the gain is very small and the code is more complex, so the simple version was kept.
- `getIds` and `getMousePopulation` return **copies**. Code outside `Population` can read the mice, but cannot add or remove mice from the internal array without going through the methods that check the rules.

### In the second part of the project

The array is the right choice for this first part, but it has clear limits: every search is O(n), and the maximum size is fixed. In the **second part of the project**, the mice will be stored in **other data structures** studied later in the course (such as the collections of the Java Collections Framework). The goal will be to compare them with the array and to choose the best one for each operation, for example a structure that finds a mouse by its code without going through all the mice.

Because the array is `private` and is only used inside `Population`, this change will only affect `Population`. The rest of the program uses the public methods (`addMouse`, `deleteMouse`, `getIds`...), so it will not need to change.

---

## User interface

### Main menu

```
LAB MOUSES MENU
Active population: Plantilla Atleti, 8 mice (file: poblacion_ejemplo.csv)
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
```

The second line shows the state: if there is an active population, its name, how many mice it has, and the associated file (or `not saved yet`).

| Option | What it does |
|---|---|
| 0. Exit | Ends the program. |
| 1. Open population | Asks for a file and loads it. If the file is wrong, the active population does not change. |
| 2. Create population | Asks for the name, the person in charge and the days, and creates an empty population. It has no file yet. |
| 3. Add mouse | Asks for all the data of a mouse and adds it. It is rejected if a value is wrong or the code is already used. |
| 4. List mice | Shows the reference codes of all the mice. |
| 5. Delete mouse | Asks for a code and removes that mouse. |
| 6. Modify mouse | Asks for a code and opens a submenu (see below). |
| 7. Show mouse | Shows all the data of a mouse, its mutations and if it is sterile or polygamous. |
| 8. Save | Saves to the associated file. If there is no file yet, it works like Save as. |
| 9. Save as | Asks for a file name and saves there. If the file exists, it asks before overwriting it. This file becomes the associated file. |

Options 3 to 9 need an active population. Options 5, 6 and 7 also need at least one mouse. In both cases the program shows a message and goes back to the menu.

### Modify submenu

```
1. Reference code
2. Weight
3. Temperature
4. Observations
5. Birth date
6. Sex and chromosomes
0. Back
```

Each change is checked **before** it is applied. If the new value is wrong, the message `Change rejected: ...` is shown and the mouse keeps its old data. When the sex changes, the program asks again for the chromosomes, so they always match the new sex.

### Reading from the keyboard

`InputKeyboard` always reads a **whole line** with `Scanner.nextLine()` and then converts it. If the format is wrong, it **asks the same question again**:

| Method | Accepts | If the format is wrong |
|---|---|---|
| `readInt` | An integer | `"abc" is not an integer, try again.` |
| `readFloat` | A decimal number with a dot, like `37.5` | Asks again |
| `readDate` | A date `YYYY-MM-DD` | Asks again |
| `readYesNo` | `y` or `n` | `Answer y or n.` |
| `readSex` | `M` or `F` | `Answer M or F.` |

So a typo in one field does not make the user lose all the data of a mouse. The **format** is checked here. The **rules** (for example, a temperature between 30 and 45) are checked by the model.

---

## CSV file format

Each population is saved in its own CSV file:

- Encoding: **UTF-8**.
- Fields separated by **`;`**.
- Dates as `YYYY-MM-DD`, decimals with a **dot**, mutations as `true` or `false`.

### Columns

Every line has **13 columns**, in this order:

| # | Column | `POBLACION` row | `RATON` row |
|---|---|---|---|
| 0 | `tipo` | `POBLACION` | `RATON` |
| 1 | `nombrePoblacion` | name | empty |
| 2 | `responsable` | person in charge | empty |
| 3 | `dias` | days in the lab | empty |
| 4 | `codigo` | empty | reference code |
| 5 | `fechaNacimiento` | empty | birth date |
| 6 | `peso` | empty | weight in grams |
| 7 | `sexo` | empty | `MACHO` or `HEMBRA` |
| 8 | `temperatura` | empty | temperature |
| 9 | `observaciones` | empty | observations (can be empty) |
| 10 | `mutacionX1` | empty | first X mutated |
| 11 | `mutacionX2` | empty | second X mutated (**empty for a male**) |
| 12 | `mutacionY` | empty | Y mutated (**empty for a female**) |

### Example

The file `PracticaAnimalarioAED/poblacion_ejemplo.csv` is the example used in the checks. It stores the squad of Atlético de Madrid as a population of mice, with its coach as the person in charge:

```
tipo;nombrePoblacion;responsable;dias;codigo;fechaNacimiento;peso;sexo;temperatura;observaciones;mutacionX1;mutacionX2;mutacionY
POBLACION;Plantilla Atleti;Diego Simeone;30;;;;;;;;;
RATON;;;;JAN-OBLAK;1993-01-07;87;MACHO;36.8;sano;false;;true
RATON;;;;ANTOINE-GRIEZMANN;1991-03-21;73;MACHO;37.0;ok;true;;false
RATON;;;;KOKE-RESURRECCION;1992-01-08;77;MACHO;36.9;capitan;false;;true
RATON;;;;JULIAN-ALVAREZ;2000-01-31;71;MACHO;37.1;sano;false;;false
RATON;;;;MARCOS-LLORENTE;1995-01-30;74;MACHO;37.2;ok;true;;true
RATON;;;;JOSE-MARIA-GIMENEZ;1995-01-20;80;MACHO;36.7;recuperado;false;;false
RATON;;;;PABLO-BARRIOS;2003-06-15;75;MACHO;37.0;sano;false;;true
RATON;;;;ALEXANDER-SORLOTH;1995-12-05;90;MACHO;37.3;ok;true;;false
```

- Line 1 is the **header**, always the same.
- Line 2 is the only `POBLACION` row. Its last 9 columns are empty (nine `;` in a row).
- Then there is one `RATON` row per mouse. The first 3 data columns are empty (`RATON;;;;`).
- All the mice are males, so `mutacionX2` is always empty (`;;` between `mutacionX1` and `mutacionY`). For a female, `mutacionY` would be the empty one.
- The four combinations of mutations appear in the file. For example, `MARCOS-LLORENTE` has both chromosomes mutated, so the program shows him as sterile and polygamous, and `JULIAN-ALVAREZ` has none, so he is neither.

### Writing a file (`OutputFile`)

```java
try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
    bw.write(HEADER);                       bw.newLine();
    bw.write(populationToCSV(population));  bw.newLine();
    for (Mouse mouse : population.getMousePopulation()) {
        bw.write(mouseToCSV(mouse));        bw.newLine();
    }
}
```

1. `FileWriter` opens the file with UTF-8, and `BufferedWriter` adds a buffer and `newLine()`.
2. **try-with-resources** closes the file at the end, even if there is an error. When the file is closed, the buffer is written to the disk.
3. `populationToCSV` and `mouseToCSV` build each line by joining the values with the delimiter.
4. The temperature is joined with `+`, not with `printf`. `printf` uses the language of the computer, so in Spanish it would write `37,2` with a comma.

### Reading a file (`InputFile`)

```text
    +------------------------------------+
    | Open the file with BufferedReader  |
    +------------------------------------+
                       |
                       v
    +------------------------------------+            +---------------------------------+
    | Read line 1. Is it null?           |-- yes ---->| ERROR: the file is empty        |
    +------------------------------------+            +---------------------------------+
                       | no
                       v
    +------------------------------------+            +---------------------------------+
    | Is line 1 equal to HEADER?         |-- no ----->| ERROR: not the expected header  |
    +------------------------------------+            +---------------------------------+
                       | yes
                       v
    +------------------------------------+            +---------------------------------+
 +->| Read the next line. Is it null?    |-- yes ---->| End of the file:                |
 |  +------------------------------------+            | - no POBLACION row: ERROR       |
 |                     | no                           | - otherwise: return population  |
 |                     |                              +---------------------------------+
 |                     v
 |  +------------------------------------+            +---------------------------------+
 |  | splitCSV: exactly 13 fields?       |-- no ----->| ERROR: wrong number of columns  |
 |  +------------------------------------+            +---------------------------------+
 |                     | yes
 |                     v
 |  +------------------------------------+            +---------------------------------+
 |  | Look at the "tipo" column          |-- other -->| ERROR: unknown row type         |
 |  +------------------------------------+            +---------------------------------+
 |             |                     |
 |             | POBLACION           | RATON
 |             v                     v
 |   +-------------------+  +----------------+
 |   | populationFromCSV |  | mouseFromCSV   |
 |   |                   |  | + addMouse     |
 |   +-------------------+  +----------------+
 |             |                     |
 +-------------+---------------------+
```

- The file is read with `while ((line = br.readLine()) != null)`. `readLine()` returns `null` at the end of the file.
- **`splitCSV`** divides a line into its 13 fields. It does not use `line.split(";")`, because `split` removes the empty fields at the end of a line, and a `POBLACION` row ends with 9 empty fields. Instead, it reads the line **character by character**: each `;` ends a field. If the line does not have exactly 13 fields, it throws an error.
- **`populationFromCSV`** and **`mouseFromCSV`** convert the fields to the right types (`Integer.parseInt`, `Float.parseFloat`, `LocalDate.parse`) and create the objects. The constructors of `Population` and `Mouse` check all the rules, so a file edited by hand cannot create invalid data.
- **`readBoolean`** only accepts `true` or `false`. `Boolean.parseBoolean` is not used because it never fails: it would read a typo like `ture` as `false` without any warning.
- `MACHO`/`HEMBRA` in the file become `Sex.Male`/`Sex.Female` in the program. A male with a value in `mutacionX2`, or a female with a value in `mutacionY`, is rejected.
- Repeated codes are rejected by `population.addMouse`.

If **any** line is wrong, the method throws an exception and **does not return a population**.

---

## Error handling

The program uses a small set of exceptions, always in the same way:

| Exception | Who throws it | Meaning |
|---|---|---|
| `IllegalArgumentException` | Constructors and setters of the model, `Population`, `InputFile` | A value or a line of a file is not valid |
| `NumberFormatException` | `Integer.parseInt`, `Float.parseFloat` | A text is not a number. It is a subclass of `IllegalArgumentException`, so it is handled in the same place |
| `ArrayIndexOutOfBoundsException` | `Population.addMouse` | The population already has 10,000 mice |
| `FileNotFoundException` | `FileReader` | The file to open does not exist |
| `IOException` | `FileReader`, `FileWriter` | Any other problem reading or writing a file |

The rules:

1. **The model throws, it never prints.** When a value is wrong, `Mouse` and `Population` throw `IllegalArgumentException` with a clear message and do not change any data.
2. **The file classes declare `throws IOException`** and do not catch it. They do not talk with the user, so they do not know what to do with the error.
3. **`Main` catches** the exceptions and shows the message with `OutputKeyboard`. It is the only class that talks with the user.
4. **Specific exceptions are caught, never `Exception`.** Catching `Exception` would also hide programming errors, like a `NullPointerException`.
5. **The child exception goes before its parent.** In `openPopulation`, `FileNotFoundException` is caught before `IOException`. If it were the other way round, the second `catch` could never run and the code would not compile.

### A failed load never replaces the active population

```java
Population loaded = InputFile.getPopulationFromFile(file);
population = loaded;      // only runs if the whole file was correct
currentFile = file;
```

If the file has any error, `getPopulationFromFile` throws an exception, the next two lines never run, and the program jumps to the `catch`. The population that was active before stays exactly as it was.

---

## Design decisions

### Utility classes with static methods

`InputKeyboard`, `OutputKeyboard`, `InputFile` and `OutputFile` have only `static` methods and no attributes (except the `Scanner` and the constants). They do a job but do not store data, so there is no reason to create objects of them.

### One `Scanner` for the whole program

`InputKeyboard` has one `static final Scanner`. It is **never closed**, because closing it would also close `System.in`, and the keyboard could not be read again.

### Rules in one place

The rules of the data (positive weight, temperature range, days range, non-empty texts, valid chromosomes) are checked **only** in the constructors and setters of the model. `InputKeyboard` and `InputFile` only check the **format** (that a number is a number, that a date is a date). This way, a rule is never written twice, and data from the keyboard and data from a file follow exactly the same rules.

### Changing final attributes: `replaceMouse`

`birthDate`, `sex`, `cr1` and `cr2` are `final`, so they cannot change. To change them, `Main` creates a **new** `Mouse` with the new values (which checks them in the constructor) and only then replaces the old one:

```java
Mouse newMouse = new Mouse(...new values...);   // if a value is wrong, it fails here
mouse = replaceMouse(mouse, newMouse);          // only runs if newMouse is valid
```

If the new mouse is not valid, the exception is thrown before anything is removed, so the old mouse stays in the population.

### Changing the reference code

`Mouse.setMouseId` is **package-private**: a mouse cannot check by itself if a code is already used by another mouse. The code is changed with `Population.changeMouseId`, which first checks that the new code is free (changing a code to the same code is allowed).

### The associated file: Save and Save as

`Main` keeps a `File currentFile`: the file the population was opened from or last saved to. `null` means it has never been saved.

- **Save** uses `currentFile` without asking. If it is `null`, it works like Save as.
- **Save as** always asks for a file. If the save works, that file becomes `currentFile`. The old file is not deleted.
- **Create population** sets `currentFile` back to `null`, so a new population is never saved by mistake over the file of the previous one.

Both options call the same method, `writeTo(File)`, which writes the file and handles the errors.

### `checkPopulation`

Almost every option started with the same lines: "if there is no population, say it and return". These checks are now in one method:

```java
if (!checkPopulation(true)) return;    // needs at least one mouse
if (!checkPopulation(false)) return;   // a population is enough
```

### The delimiter: a `char` and a `String`

`OutputFile` defines the delimiter twice:

```java
public static final char DELIMITER = ';';
static final String SEP = String.valueOf(DELIMITER);
```

- `DELIMITER` is a `char`, as in the UML design. It makes it clear that the delimiter is one single character, and `InputFile` can compare it directly with `line.charAt(i) == DELIMITER`.
- `SEP` is the same delimiter as a `String`, used by `OutputFile` to join texts with `+`. This is needed because a `char` is a number in Java (`';'` is 59). If no `String` has appeared yet in an expression, `+` adds numbers instead of joining texts: `25 + ';'` gives `84`, but `25 + ";"` gives `"25;"`.
- `SEP` is calculated from `DELIMITER`, so the delimiter is defined in only one place.

The other option was to use only `String DELIMITER = ";"`. It would also work, but `InputFile` would need `c == DELIMITER.charAt(0)`, and a `String` does not guarantee that the delimiter is one character.

---

## Testing

The model is tested with **JUnit 5**. There are **54 tests** in `test/LabMouses/`:

| Test class | Tests | What is checked |
|---|---|---|
| `ChromosomeTest` | 3 | The constructor stores the type and the mutation, and rejects a null type |
| `MouseTest` | 29 | Valid data is stored, texts are trimmed, every invalid value is rejected (code, date, weight, sex, chromosomes, temperature limits), impossible chromosome combinations are rejected, and sterility and polygamy are correct for every case |
| `PopulationTest` | 22 | Valid and invalid populations, limits of the days, adding (null mouse, repeated code, maximum size), finding, removing (also the last mouse, and adding again after removing), changing codes (to a used code, to the same code, to an invalid code), and empty populations |

The tests check the **limits** of each rule, not only normal values. For example, a weight of 1 g and temperatures of exactly 30.0 and 45.0 °C must be valid, and a weight of 0 g must be rejected.

Run them with `mvn test` or from IntelliJ.

---

## Development history

The project was built step by step, with small commits. The main stages were:

1. **Domain model.** `Mouse`, `Population`, `Chromosome` and the enums, with their validation, and the JUnit tests.
2. **First version of `Main`.** Menu with add, list, delete, modify and show. Sequential search, first with a sentinel and then without it.
3. **Study of Java I/O.** Small experiments to understand streams: copying a file byte by byte, with a manual buffer and with `BufferedInputStream`/`BufferedOutputStream`, and reading the keyboard with `BufferedReader` and with `Scanner`.
4. **`OutputKeyboard`.** All the messages, menus and the data of a mouse moved out of `Main`, one method at a time.
5. **`InputKeyboard`.** The `Scanner` and every keyboard reading moved out of `Main`: first `readText` and `readInt`, then `readFloat`, `readDate`, `readYesNo` and `readSex`, and finally `getChromosome`, `getMouseFromKeyboard` and `getPopulationFromKeyboard`.
6. **Saving.** Getters in `Population`, `OutputFile` with the header and the `POBLACION` row, the Save as and Save options, and the `RATON` rows.
7. **Opening.** `InputFile`, step by step: the header, `splitCSV`, `populationFromCSV`, `mouseFromCSV` and `readBoolean`, and the Open option in `Main`.
8. **Clean-up.** `Population` no longer prints messages, and `Main` catches only specific exceptions.

---

## Known limitations and next steps

These points are not finished yet:

- **Unsaved changes.** The program does not warn the user before Open, Create or Exit when there are changes that have not been saved. This needs a `boolean` in `Main` that is set to `true` after every change and to `false` after every save.
- **CSV quoting.** A text that contains `;` (in the name, the person in charge, a code or the observations) is written as it is. The line then has 14 columns and the file cannot be opened again. Until quoting is added, those texts should not contain `;`.
- **Error messages for files.** The messages say what is wrong but not in which line. Also, an empty line in the file, or the invisible character (BOM) that Excel adds when it saves a UTF-8 file, makes the file be rejected.
- **Temperature `NaN`.** The text `NaN` is accepted as a temperature, because any comparison with `NaN` is `false`. The check should also use `Float.isNaN`.
- **Tests for the file classes.** There are no JUnit tests yet for `InputFile` and `OutputFile` (for example: save and load the same population, load an empty population, and reject wrong files).

---

## Author

**Alex Martínez Fernández**, Biomedical Engineering student, Universidad San Pablo CEU.

GitHub: [alex-martinez-fernandez](https://github.com/alex-martinez-fernandez)

Academic project for the course Algorithms and Data Structures. The genetic model is simplified for teaching.
