package Hewanian;

import Darwinian.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * This class runs a Darwin simulation.
 */
public class Darwin {
    private static final Scanner scanner = new Scanner((System.in));

    /**
     * Prompt for species filenames and colors, generate the starting world and
     * creatures, then run the Darwin simulation.
     */
    public static void main(String[] args) {
        Random random = new Random();
        List<Creature> gameCreatures = new ArrayList<>();

        // Take world dimensions
        System.out.println("Enter the desired world width and height. ");

        int worldWidth = scanner.nextInt(); // Example size
        int worldHeight = scanner.nextInt();

        scanner.nextLine();

        // Create and initialize world
        World world = new World(worldWidth, worldHeight);
        WorldMap.initialize(worldWidth,worldHeight);

        // Create the flytrap and rover species
        Species flytrap = new Species("species/Flytrap.txt", Color.BLUE);
        Species rover = new Species("species/Rover.txt", Color.RED);

        // Take species input information
        System.out.println("Enter the challenger species filename: ");
        String newSpecies = scanner.nextLine();

        System.out.println("Enter the challenger species RGB values: ");
        int red = scanner.nextInt();
        int green = scanner.nextInt();
        int blue = scanner.nextInt();

        Color speciesColor = new Color(red,green,blue);

        // Create given species type
        Species challengerSpecies = new Species(newSpecies, speciesColor);

        // Find world center and place challenger species creature
        int centerX = (int) Math.ceil(worldWidth / 2.0);
        int centerY = (int) Math.ceil(worldHeight / 2.0);
        Position centerPos = new Position(centerX, centerY);

        Direction startingDir = Direction.random();

        // Create creature of given species type
        Creature challengerCreature = new Creature(challengerSpecies, world, centerPos, startingDir);

        // Add challenger creature to the list of gameCreatures
        gameCreatures.add(challengerCreature);

        // Provide the number of flytraps and rovers to prepopulate the game board with
        System.out.println("Enter the respective number of flytraps and rovers on the world game board: ");
        int numFlytraps = scanner.nextInt();
        int numRovers = scanner.nextInt();

        // Close the scanner
        scanner.close();

        // Add flytraps
        gameCreatures.addAll(randomCreaturePlacing(world, flytrap, numFlytraps));

        // Add Rovers
        gameCreatures.addAll(randomCreaturePlacing(world, rover, numRovers));

        // Draw all creatures in their initial positions
        for (Creature creature : gameCreatures) {
            WorldMap.drawCreature(creature);
        }

        // Run the simulation loop with visualization
        int SIMULATION_STEPS = 1000; // Example number of simulation steps
        for (int step = 0; step < SIMULATION_STEPS; step++) {
            System.out.println("Simulation Step " + (step + 1));

            // Execute actions for all creatures
            for (Creature creature : gameCreatures) {
                Position preExecutePos = creature.position();
                creature.execute();

                if (!creature.position().equals(preExecutePos)) {
                    WorldMap.drawMovedCreature(creature, preExecutePos);
                }
            }
            WorldMap.pause(500);
            }
        System.exit(0);
        }

        //randomly places creature
        public static List<Creature> randomCreaturePlacing(World world, Species species, int numCreature) {
            Random random = new Random();
            List<Creature> creatures = new ArrayList<>();
            Creature cr = null;

            for (int i = 0; i < numCreature; i++) {
                Direction randomDir = Direction.random();

                Position randomPos = null;
                boolean validPos = false;

                while (!validPos) {
                    int randX = random.nextInt((world.width()));
                    int randY = random.nextInt((world.height()));

                    randomPos = new Position(randX, randY);

                    if ((world.get(randomPos) == null) && (world.inBounds(randomPos))) {
                        validPos = true;
                    }
                }
                cr = new Creature(species, world, randomPos, randomDir);
                creatures.add(cr);
            }
            return creatures;
        }
    }

