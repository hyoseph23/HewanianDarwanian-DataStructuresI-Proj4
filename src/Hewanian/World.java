package Hewanian;
import java.util.Random;
import Darwinian.*;

/**
 * This class represents the two-dimensional world during a Darwin simulation.
 * Each position of the world may be populated either by nothing or by a single
 * creature.
 */
public class World {
    private final int width; //Width of the game world grid
    private final int height; //Height of the game world grid
    private Creature[][] creatureGrid; //2D array to hold creatures of the game board

    /**
     * Create a new world consisting of width columns and height rows. Initially,
     * the world contains no creatures.
     * 
     * @param width The width of the world.
     * @param height The height of the world.
     */
    public World(int width, int height) {
        this.width = width;
        this.height = height;
        this.creatureGrid = new Creature[width][height];
    }

    /**
     * Display the game board with creatures in their respective positions.
     */
    public void showBoard() {
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (this.creatureGrid[row][col] != null) {
                    System.out.print(this.creatureGrid[row][col] + " "); // Print the creature
                } else {
                    System.out.print(" ");
                }
            }
            System.out.println();
        }
    }

    /**
     * Get the height of the world.
     * 
     * @return The world height.
     */
    public int height() {
        return height;
    }

    /**
     * Get the width of the world.
     * 
     * @return The world width.
     */
    public int width() {
        return width;
    }

    /**
     * Check whether the given position is within the bounds of the world (i.e.,
     * its x and y coordinates specify a valid world position).
     * 
     * @param pos The position to check.
     * @return Whether the given position is within the world bounds.
     */
    public boolean inBounds(Position pos) {
        if ((pos.getX() > 0) && (pos.getX() < this.width) && (pos.getY() > 0) && (pos.getY() < this.height)) {
            return true;
        }
        return false;
    }

    /**
     * Get a random position within the bounds of the world. All valid world
     * positions (occupied or not) are returned with equal probability.
     * 
     * @return A random position within the world.
     */
    public Position randomPosition() {
        Random rand = new Random();
        int x = rand.nextInt(width);
        int y = rand.nextInt(height);
        return new Position(x, y);
    }

    /**
     * Update the given world position to contain the given creature (which may be
     * null, in which case the world position is cleared).
     * 
     * @param pos The position to update.
     * @param creature The creature to place at the given position, or null.
     */
    public void set(Position pos, Creature creature) {
        int x = pos.getX();
        int y = pos.getY();

        if (inBounds(pos)) {
            creatureGrid[x][y] = creature;
        }
    }

    /**
     * Get the creature at the given position of the board, or null if no creature
     * occupies that position.
     * 
     * @param pos The position to get.
     * @return The creature at the specified position, or null.
     */
    public Creature get(Position pos) {
        int x = pos.getX();
        int y = pos.getY();

        if(inBounds(pos)) {
            return creatureGrid[x][y];
        }
        return null;
    }
}


