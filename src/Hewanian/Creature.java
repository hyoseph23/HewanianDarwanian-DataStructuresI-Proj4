package Hewanian;

import Darwinian.*;

/**
 * This class represents one creature in a Darwin simulation. Each creature is
 * of a particular species and has a position and direction within the
 * simulation world. In addition, each creature must remember its current
 * position within its species program, which tells it which instruction to
 * execute next. Lastly, creatures are responsible for drawing themselves in the
 * graphical world map and updating the map appropriately as actions are taken.
 */
public class Creature {
    private Species species;
    private World world;
    private Position pos;
    private Direction dir;
    private int programCount;

    /**
     * Create a creature of the given species, within the given world, with the
     * indicated starting position and direction.
     */
    public Creature(Species species, World world, Position pos, Direction dir) {
        if (species == null || world == null || pos == null || dir == null) {
            throw new IllegalArgumentException("An entry must be provided for all fields. " +
                    "(species, world, position and direction. ");
        }

        if (!world.inBounds(pos)) {
            throw new IllegalArgumentException("Initial creature position is out of bounds for the given world.");
        }

        this.species = species;
        this.world = world;
        this.pos = pos;
        this.dir = dir;
        this.programCount = 0; //will start at the first instruction in species.txt file
        this.world.set(pos, this);
    }

    /**
     * Get the current species of the creature.
     *
     * @return The current creature species.
     */
    public Species species() {
        return this.species;
    }

    /**
     * Get the current direction of the creature.
     *
     * @return The current creature direction.
     */
    public Direction direction() {
        return this.dir;
    }

    /**
     * Get the current position of the creature.
     *
     * @return The current creature position.
     */
    public Position position() {
        return this.pos;
    }

    private void jumpTo(String label) {
        int targetAddress = species.getLabelAddress(label);
        if (label != null) {
            this.programCount = targetAddress;
        } else {
            throw new IllegalArgumentException("Invalid label: " + label);
        }
    }

    private void hop() {
        Position nextPos = this.pos.getAdjacent(this.dir);
        if (this.world.inBounds(nextPos) && world.get(nextPos) == null) {
            this.world.set(this.pos, null);
            this.world.set(nextPos, this);
            this.pos = nextPos;
        }
    }

    /**
     * Turn the creature left.
     */
    private void turnLeft() {
        this.dir = this.dir.left();
    }

    /**
     * Turn the creature right.
     */
    private void turnRight() {
        this.dir = this.dir.right();
    }

    /**
     * Tries to infect the neighboring creature if it is of a different species.
     * The creature will "infect" another by changing its species type to that of the current creature's species
     * With changing species type, the target creature's programCount variable is set to 0.
     */
    private void infect() {
        Position nextPos = this.pos.getAdjacent(this.dir);
        Creature targetInfect = this.world.get(nextPos);
        if (targetInfect != null && !(targetInfect.species() == this.species)) {
            targetInfect.species = this.species;
            targetInfect.programCount = 0;
        }
    }

    /**
     * Checks if the adjacent position in the current direction is unoccupied by another creature
     *
     * @return true if the adjacent position is within bounds and unoccupied, false otherwise.
     */
    private boolean isEmpty() {
        Position nextPos = this.pos.getAdjacent(this.dir);
        return (this.world.inBounds(nextPos) && this.world.get(nextPos) == null);
    }

    /**
     * Checks if the adjacent position in the current direction is an out-of-bounds wall.
     *
     * @return true if the adjacent position is a wall, false otherwise.
     */
    private boolean isWall() {
        Position nextPos = this.pos.getAdjacent(this.dir);
        return !this.world.inBounds(nextPos);
    }

    /**
     * Checks if the adjacent position in the current direction is occupied by a target creature of the same species.
     *
     * @return true if the adjacent position contains a creature of the same species as the current, false otherwise.
     */
    private boolean isSame() {
        Position nextPos = this.pos.getAdjacent(this.dir);
        Creature targetInfect = this.world.get(nextPos);
        return ((targetInfect != null) && (targetInfect.species == this.species));
    }

    /**
     * Checks if the adjacent position in the current direction is occupied by a target creature of a different species.
     *
     * @return true if the adjacent position contains a creature of a different species as the current, false otherwise.
     */
    private boolean isEnemy() {
        Position nextPos = this.pos.getAdjacent(this.dir);
        Creature targetInfect = this.world.get(nextPos);
        return ((targetInfect != null) && (targetInfect.species != this.species));
    }

    /**
     * Repeatedly execute instructions from the creature's program until one of
     * the 'terminating' instructions (hop, left, right, or infect) is executed.
     */
    public void execute() {
        while (true) {
            // Find the current instruction and corresponding opcode/label pair
            Instruction currentInstruct = this.species.programStep(this.programCount);
            Opcode opcode = currentInstruct.getOpcode();
            String label = currentInstruct.getLabel();

            // Complete one of the following cases dependent on world board and species instructions
            switch (opcode) {
                case LEFT:
                    turnLeft();
                    this.programCount++;
                    return;
                case RIGHT:
                    turnRight();
                    this.programCount++;
                    return;
                case HOP:
                    hop();
                    this.programCount++;
                    return;
                case INFECT:
                    infect();
                    this.programCount++;
                    return;
                case IFEMPTY:
                    if (isEmpty()) {
                        jumpTo(label);
                    } else {
                        this.programCount++;
                    }
                    break;
                case IFWALL:
                    if (isWall()) {
                        jumpTo(label);
                    } else {
                        this.programCount++;
                    }
                    break;
                case IFSAME:
                    if (isSame()) {
                        jumpTo(label);
                    } else {
                        this.programCount++;
                    }
                    break;
                case IFENEMY:
                    if (isEnemy()) {
                        jumpTo(label);
                    } else {
                        this.programCount++;
                    }
                    break;
                case IFRANDOM:
                    if (Math.random() < 0.5) {
                        jumpTo(label);
                    } else {
                        this.programCount++;
                    }
                    break;
                case GO:
                    jumpTo(label);
                    break;
                case LABEL:
                    this.programCount++; // Just skip over the label
                    break;
                default:
                    throw new IllegalStateException(opcode + "is unkown");
            }
        }
    }
}


