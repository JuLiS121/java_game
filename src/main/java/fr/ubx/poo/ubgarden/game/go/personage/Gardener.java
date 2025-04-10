/*
 * Copyright (c) 2020. Laurent Réveillère
 */

package fr.ubx.poo.ubgarden.game.go.personage;

import fr.ubx.poo.ubgarden.game.Direction;
import fr.ubx.poo.ubgarden.game.Game;
import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.GameObject;
import fr.ubx.poo.ubgarden.game.go.Movable;
import fr.ubx.poo.ubgarden.game.go.PickupVisitor;
import fr.ubx.poo.ubgarden.game.go.WalkVisitor;
import fr.ubx.poo.ubgarden.game.go.bonus.EnergyBoost;
import fr.ubx.poo.ubgarden.game.go.decor.*;
import fr.ubx.poo.ubgarden.game.go.decor.ground.Grass;

public class Gardener extends GameObject implements Movable, PickupVisitor, WalkVisitor {
    private final int energy;
    private Direction direction;
    private boolean moveRequested = false;
    private int insecticideCount;
    private int diseaseLevel;
    private int currentEnergy;

    public Gardener(Game game, Position position) {

        super(game, position);
        this.direction = Direction.DOWN;
        this.energy = game.configuration().gardenerEnergy();
        this.diseaseLevel = 0;
        this.currentEnergy= energy;
    }

    public void pickUp(EnergyBoost energyBoost) {
        int boost = 50;
        currentEnergy = Math.min(energy, currentEnergy + boost);
        energyBoost.remove();
    }


    public int getEnergy() {
        return this.energy;
    }


    public void requestMove(Direction direction) {
        if (direction != this.direction) {
            this.direction = direction;
            setModified(true);
        }
        moveRequested = true;
    }

    @Override
    public final boolean canMove(Direction direction) {
        switch (direction){
            case UP -> {
                return this.getPosition().y() > 0;
            }
            case LEFT -> {
                return this.getPosition().x() > 0;
            }
        }
        return true;
    }

    @Override
    public Position move(Direction direction) {
        Position nextPos = direction.nextPosition(getPosition());
        Decor next = game.world().getGrid().get(nextPos);

        if (next != null && next.walkableBy(this)) {
            setPosition(nextPos);
            next.pickUpBy(this);
            // Consommation d'énergie
            currentEnergy = Math.max(0, currentEnergy - 1);
            return nextPos;
        } else {
            System.out.println("Cannot move to: " + next);
        }
        return getPosition();
    }


    public void update(long now) {
        if (moveRequested) {
            currentEnergy = Math.max(0, currentEnergy - 1);
            move(direction);
        } else {
            if (currentEnergy < energy) {
                currentEnergy++;
            }
        }
        moveRequested = false;
    }

    public void hurt(int damage) {
    }

    public void hurt() {
        hurt(1);
    }

    public Direction getDirection() {
        return direction;
    }


    public void setPosition(Position position) {
        super.setPosition(position); // Mise à jour de la position
        game.world().getGrid().get(position).pickUpBy(this); // Ramasse l'objet s'il y en a un
        setModified(true); // Marque l'objet comme modifié
    }
    public boolean canWalkOn(Decor decor) {
        if (decor instanceof Grass) {
            return true;
        } else if (decor instanceof Land) {
            return true;
        } else if (decor instanceof Tree) {
            return false;
        } else if (decor instanceof Flowers) {
            return false;
        } else if (decor instanceof Hedgehog) {
            return false;
        } else if (decor instanceof ClosedDoor) {
            return false;
        } else if (decor instanceof OpenedDoor) {
            return true;
        }
        return false;
    }
    public int getInsecticideCount() {
        return insecticideCount;
    }
    public int getDiseaseLevel() {
        return diseaseLevel;
    }

    public int  getCurrentEnergy() {
        return  currentEnergy;
    }
}