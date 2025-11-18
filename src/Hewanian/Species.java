package Hewanian;

import Darwinian.*;

import java.awt.Color;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * This class represents a type of creature in a Darwin simulation. All
 * creatures of a given species execute the instructions of that species's
 * Darwin program, which specify how the creatures behave in the world. Each
 * Darwin program consists of a set of ordered instructions, each with an
 * instruction address (starting from address 0, like an index). At any given
 * time, each creature is at some instruction address, and continues executing
 * from that point the next time the creature acts. All creatures of a given
 * species are represented by a particular color.
 */
public class Species {
    private String name;
    private Color color;
    private List<Instruction> program;
    private Map<String, Integer> labelInstructMap;

    /**
     * An exception indicating that the given Species program file is malformed.
     */
    public static class BadSpeciesException extends RuntimeException {
        public BadSpeciesException(String message) {
            super(message);
        }
    }

    /**
     * Create a new species using the given Darwin program and the specified
     * color. May throw a BadSpeciesException if the given file does not exist or
     * does not contain a well-formed Darwin program.
     * Utilizes the loadProgram method to update program and labelInstructMap.
     *
     * @param filename The filename of a Darwin program.
     * @param color    The color to use for this species.
     */
    public Species(String filename, Color color) {
        this.color = color;
        this.program = new ArrayList<>();
        this.labelInstructMap = new HashMap<>();
        loadProgram(filename);
    }

    /**
     * Creates a file path and reads every line to then update the program and labelInstructMap instances.
     * This method will throw IOException if the given file does not exist in the correct directory.
     * This method will throw BadSpeciesException if the given file format is unreadable.
     *
     * @param filename The filename of a Darwin program.
     */
    private void loadProgram(String filename) {
        Path path = Paths.get(filename);

        if (!Files.exists(path)) {
            throw new BadSpeciesException(filename + "does not exist.");
        }

        // Assign species name from the given file
        name = filename.replaceFirst("[.]txt$", "");
        name = name.replaceFirst("species/", ""); //find a more generic way to do this

        try {
            List<String> Specieslines = Files.readAllLines(path);
            int address = 0;

            for (String line : Specieslines) {
                if (line.isEmpty() || line.startsWith("#") || line.equals(name)) {
                    continue;
                } else {
                    // Split the line into opcode and Label
                    String[] lineParts = line.split("\\s+", 2);

                    String opcodeStr = lineParts[0];
                    String label = (lineParts.length > 1) ? lineParts[1] : null;

                    // Identify label type opcode
                    if (opcodeStr.contains(":")) {
                        label = opcodeStr.replace(":", ""); //possible issue here
                        opcodeStr = "label";
                    }

                    Opcode opcode = Opcode.fromString(opcodeStr);

                    if (opcode == null) {
                        throw new BadSpeciesException("Invalid opcode at line #" + address);
                    }

                    // Create instruction type to form
                    Instruction instruction;

                    // Assign labels to opcode if the label exists and opcode type accepts label
                    if (label != null && opcode.acceptsLabel()) {
                        instruction = new Instruction(opcode, label);
                        if (opcode == Opcode.LABEL) {
                            labelInstructMap.put(label, address);
                        }
                    } else {
                        instruction = new Instruction(opcode);
                    }

                    // Add the newly created instruction to the program instance
                    this.program.add(instruction);
                    address++;
                }
            }

        } catch (IOException e) {
            System.out.println("Error. Can't read the file. " + e.getMessage());
            throw new BadSpeciesException("Failed to read the species file: " + filename);
        } catch (BadSpeciesException e) {
            System.out.println("Error. Species format is unreadable. " + e.getMessage()); //problem #1
            throw e; // Re-throw to propagate the error
        } catch (Exception e) {
            System.out.println("Unexpected error when loading species program: " + e.getMessage());
            throw new BadSpeciesException("Unexpected error occurred in file: " + filename);
        }
    }

    /**
     * Get the name of the species.
     *
     * @return The species name.
     */
    public String getName() {
        return this.name;
    }

    /**
     * Get the color of the species.
     *
     * @return The species color.
     */
    public Color getColor() {
        return this.color;
    }

    /**
     * Get the number of instructions in the species program.
     *
     * @return The number of species program instructions.
     */
    public int programSize() {
        return this.program.size();
    }

    /**
     * Get a particular instruction from the species program.
     *
     * @param address The address of the desired instruction.
     * @return The specified instruction.
     */
    public Instruction programStep(int address) {
        if (address < 0 || address >= this.program.size()) {
            throw new IndexOutOfBoundsException(address + "is invalid instruction address.");
        }
        return (this.program.get(address));
    }

    /**
     * Get the address of the instruction within the species program corresponding
     * to the given label. Assumes that a label instruction with the given name
     * exists within the species program.
     *
     * @param label The name of the label to lookup.
     * @return The instruction address of the given label.
     */
    public int getLabelAddress(String label) {
        if (!labelInstructMap.containsKey(label)) {
            throw new IllegalArgumentException(label + "is not a found. ");
        }
        return labelInstructMap.get(label);
    }

    /**
     * Construct a string representation of the species program in some reasonable
     * format. Useful for debugging.
     *
     * @return A string representing the species program.
     */
    public String programToString() {
        String prgm = ("Species Program: " + name + "\n");
        for (Instruction instruction : this.program) {
            prgm += (": " + instruction + "\n");
        }
        return prgm;
    }
}


