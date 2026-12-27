# University Course Planner

This is my term project for Data Structures (Project 4).
Berke Canayaz, 1008834

GitHub: https://github.com/Janyzzz/course-planner

The program keeps a list of courses and their prerequisites. With it you can see
in which order you can take the courses, which ones you can take right now, and
if some prerequisites go in a circle. I store the courses as a directed graph and
compare two ways of sorting it: the DFS one from algs4 and Kahn's algorithm,
which I wrote myself in `KahnSort.java`.

## What you need
Java 11 or newer. `algs4.jar` is already in the `lib` folder.

## How to run it
In VS Code: install "Extension Pack for Java", open this folder, open
`src/planner/app/Main.java` and press Run.

In the terminal (inside the project folder):

    javac -cp lib/algs4.jar -d bin $(find src -name '*.java')
    java -cp bin:lib/algs4.jar planner.app.Main

On Windows write `;` instead of `:`.

Type the number of the option and press Enter. `0` closes the program.
Courses you add or remove are not saved to the file.

## Tests
    java -cp bin:lib/algs4.jar planner.test.PlannerTests

At the end it should say `Passed: 12, failed: 0`.

For the time measurements:

    java -cp bin:lib/algs4.jar planner.test.Benchmark

## Data
`data/courses.txt` has 30 courses and 46 prerequisites. I made this data up for
the project. To create the file again:

    java -cp bin:lib/algs4.jar planner.app.DataGenerator

## Folders
- `planner/model`: courses and reading the file
- `planner/algorithm`: my Kahn's algorithm
- `planner/app`: menu and data generator
- `planner/test`: tests and benchmark
