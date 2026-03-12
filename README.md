# Darwinian

A Java-based simulation of the Darwin game — a classic exercise in object-oriented design where competing species battle for dominance on a 2D grid. Each species follows its own set of behavioral instructions, and creatures convert enemies they encounter to their own species.

## How It Works

The game takes place on a rectangular grid populated by creatures belonging to different species. Each creature has a direction it faces and executes instructions from its species' program on every turn. Instructions include:

- **hop** — move one step forward
- **left / right** — turn 90 degrees
- **infect** — convert the creature directly ahead to your own species (if it's an enemy)
- **ifempty / ifwall / ifsame / ifenemy** — conditional jumps that let species react to their surroundings
- **go** — unconditional jump

Because each species has a different instruction set, the simulation produces emergent behavior — some species are aggressive infectors, others are evasive or defensive. The species that covers the most squares wins.

## Project Structure

```
Darwinian/
├── src/
│   ├── Darwin.java          # Main simulation engine and game loop
│   ├── Creature.java        # Represents an individual creature on the board
│   ├── Species.java         # Loads and stores a species' instruction program
│   └── World.java           # Manages the grid and creature positions
└── species/                 # Species definition files (plain-text instruction sets)
```

## Key Concepts

**Instruction-driven behavior** — Each species is defined by a plain-text program file in the `species/` directory. The simulation reads and parses these at runtime, making it easy to add new species without changing the core engine.

**Object-oriented design** — `Creature`, `Species`, and `World` are cleanly separated. A creature holds a reference to its species' program and a program counter; the world handles spatial logic; the simulation engine steps all creatures forward each turn.

**Turn-based simulation loop** — Every creature executes instructions until it performs an action (hop or infect), then yields. This ensures fair, deterministic turn ordering.

## Running the Simulation

Compile and run from the `src/` directory:

```bash
javac *.java
java Darwin <world_rows> <world_cols> <num_turns> <species1> <species2> ...
```

Example:

```bash
java Darwin 10 10 50 Flytrap Rover
```

Species files must be present in the `species/` directory.

## Built With

- Java
- HTML/CSS/JavaScript (visualization layer)

## Background

This project is based on the Darwin Game, originally designed at Stanford. It is a canonical exercise in OOP, simulation design, and instruction-set interpretation.
