package fr.ubx.poo.ubgarden.game.go.personage;

import fr.ubx.poo.ubgarden.game.Direction;
import fr.ubx.poo.ubgarden.game.Game;
import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.GameObject;
import fr.ubx.poo.ubgarden.game.go.Movable;
import fr.ubx.poo.ubgarden.game.go.PickupVisitor;
import fr.ubx.poo.ubgarden.game.go.WalkVisitor;
import fr.ubx.poo.ubgarden.game.go.bonus.Insecticide;
import fr.ubx.poo.ubgarden.game.go.decor.Decor;
import fr.ubx.poo.ubgarden.game.go.decor.Flowers;
import fr.ubx.poo.ubgarden.game.go.decor.Tree;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Wasp extends GameObject implements Movable, PickupVisitor, WalkVisitor {
    private Direction direction;
    private boolean moveRequested = false;
    private final Random random = new Random();
    private long lastMoveTime = 0;
    private final long moveFrequency;
    private final Game game;

    public Wasp(Game game, Position position) {
        super(game, position);
        this.direction = Direction.DOWN;
        this.game = game;
        this.moveFrequency = (long) (1_000_000_000 / game.getWaspMoveFrequency());
    }

    @Override
    public boolean canMove(Direction direction) {
        Position nextPos = direction.nextPosition(getPosition());
        Decor next = game.world().getGrid().get(nextPos);

        if (next != null && !next.walkableBy(this)) {
            return false;
        }

        return game.world().isInside(nextPos);
    }


    private boolean canMove(Position position) {
        if (!game.world().isInside(position))
            return false;

        Decor decor = game.world().getGrid().get(position);
        if (decor != null && !decor.walkableBy(this)) {
            return false;
        }

        return true;
    }




    @Override
    public Position move(Direction direction) {
        Position nextPos = direction.nextPosition(getPosition());
        Decor next = game.world().getGrid().get(nextPos);

        if (next != null && next.walkableBy(this)) {
            setPosition(nextPos); // Déplace la guêpe
            return nextPos;
        }


        return getPosition();
    }


    public void requestMove(Direction direction) {
        if (direction != this.direction) {
            this.direction = direction;
            setModified(true);
        }
        moveRequested = true;

        // Si le déplacement est possible, l'effectuer
        if (canMove(direction)) {
            Position nextPos = move(direction);
            setPosition(nextPos);
        }
    }

    public Direction getDirection() {
        return direction;
    }

    @Override
    public void update(long now) {
        if (now - lastMoveTime > moveFrequency) {
            lastMoveTime = now;
            moveRandomly();

            // Collision avec le jardinier
            if (this.getPosition().equals(game.getGardener().getPosition())) {
                game.getGardener().hurt(20);

                if (game.getGardener().getCurrentEnergy() <= 0) {
                    game.setGameOver(true);
                    System.out.println("Game over ! Le jardinier n'a plus d'énergie.");
                }

                game.removeWasp(this);
                System.out.println("Guêpe morte après piqûre !");
            }
        }
    }

    private void moveRandomly() {
        List<Direction> possibleDirections = new ArrayList<>();

        for (Direction direction : Direction.values()) {
            Position nextPos = direction.nextPosition(getPosition());
            if (canMove(nextPos)) {
                possibleDirections.add(direction);
            }
        }

        if (!possibleDirections.isEmpty()) {
            Direction chosen = possibleDirections.get(random.nextInt(possibleDirections.size()));
            Position nextPos = chosen.nextPosition(getPosition());

            // Vérifie si bombe
            GameObject obj = game.world().getGrid().get(nextPos);
            if (obj instanceof Insecticide) {
                game.removeWasp(this);
                System.out.println("Guêpe tuée par une bombe !");
                return;
            }

            setPosition(nextPos);
            direction = chosen;
            setModified(true);
        }
    }

    @Override
    public boolean canWalkOn(Tree tree) {
        return false;
    }


    public boolean canWalkOn(Flowers flower) {
        return false;
    }

    public void sting(Gardener gardener) {
        gardener.hurt(20);

        if (gardener.getEnergy() <= 0) {
            System.out.println("Le jardinier n'a plus d'énergie. Partie perdue !");
            game.setGameOver(true);
        }

        System.out.println("Guêpe morte après piqûre 2!");
    }



}


