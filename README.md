# COMP3000 - River Language

## Overview

This project implements a parser for a custom river/water-flow modelling language developed for COMP3000 Assignment 1.

The program scans source code written in the river language, parses it into an Abstract Syntax Tree (AST), and prints the resulting AST.

## Project Structure

- `src/` - Java implementation of the river language
- `examples/` - example programs written in the river language
- `a1_rubric.md` - responses to the assignment rubric questions

## Main Program

The main Java program is:

`src/RiverLanguage.java`

It connects the scanner, parser, and AST printer.

## Example Programs

Three example programs are provided:

- `examples/example1.txt`
- `examples/example2.txt`
- `examples/example3.txt`

The examples demonstrate river declarations, river combinations, rainfall, explicit flow amounts, and river splitting.

## Running the Program

Run `RiverLanguage.java` using JDK 21.

From the `MyRiverLanguage` directory, compile the program with:

```bash
javac src/*.java
```

To run all three example programs:

```bash
java -cp src RiverLanguage
```

The program will read and parse:

* `examples/example1.txt`
* `examples/example2.txt`
* `examples/example3.txt`

It prints the tokens and parsed Abstract Syntax Tree for each example.

To run a specific example, provide its filename as a command-line argument. For example:

```bash
java -cp src RiverLanguage examples/example2.txt
```