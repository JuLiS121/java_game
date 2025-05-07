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
import fr.ubx.poo.ubgarden.game.go.bonus.Bonus;
import fr.ubx.poo.ubgarden.game.go.bonus.EnergyBoost;
import fr.ubx.poo.ubgarden.game.go.bonus.Insecticide;
import fr.ubx.poo.ubgarden.game.go.bonus.PoisonedApple;
import fr.ubx.poo.ubgarden.game.go.decor.*;
import fr.ubx.poo.ubgarden.game.go.decor.ground.Grass;
import fr.ubx.poo.ubgarden.game.go.decor.ground.Ground;

import java.util.ArrayList;
import java.util.List;

public class Gardener extends GameObject implements Movable, PickupVisitor, WalkVisitor {
    private final int energy;
    private Direction direction;
    private boolean moveRequested = false;
    private int insecticideCount;
    private int carotsCount;
    private int diseaseLevel;
    private int currentEnergy;
    private long lastEnergyRegenTime = 0;
    private boolean carotsLeft = true;
    private long effectDuration;
    private boolean gameWon = false;

    private final List<Long> diseaseEndTimes = new ArrayList<>();

    public Gardener(Game game, Position position) {
        super(game, position);
        this.direction = Direction.DOWN;
        this.energy = game.configuration().gardenerEnergy();
        this.diseaseLevel = 1;
        this.currentEnergy= game.configuration().gardenerEnergy();
        this.carotsCount = 0;
        effectDuration = game.configuration().diseaseDuration();
    }

    public int getEnergy() {
        return this.currentEnergy;
    }

    public boolean getCarotsLeft(){ return carotsLeft;}

    public void addPoisonedAppleEffect() {
        long endTime = System.currentTimeMillis() + effectDuration;
        diseaseEndTimes.add(endTime);
        updateDiseaseLevel();
    }

    private void updateDiseaseLevel() {
        long currentTime = System.currentTimeMillis();
        diseaseEndTimes.removeIf(endTime -> endTime < currentTime);

        diseaseLevel = Math.max(1, diseaseEndTimes.size()+1);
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
        boolean hasEnergy = currentEnergy > 0;
        switch (direction){
            case UP -> {
                return this.getPosition().y() > 0 && hasEnergy;
            }
            case LEFT -> {
                return this.getPosition().x() > 0 && hasEnergy;
            }
            case RIGHT -> {
                return this.getPosition().x() < game.world().getGrid().width() -1 && hasEnergy;
            }
            case DOWN -> {
                return this.getPosition().y() < game.world().getGrid().height() -1 && hasEnergy;
            }
        }
        return hasEnergy;
    }

    @Override
    public Position move(Direction direction) {
        Position nextPos = direction.nextPosition(getPosition());
        Decor next = game.world().getGrid().get(nextPos);

        if (next != null && next.walkableBy(this) && canMove(direction)) {
            setPosition(nextPos);
            next.pickUpBy(this);

            Bonus bonus = game.world().getBonus(nextPos);
            if (bonus != null) {
                bonus.pickUpBy(this);
            }

            currentEnergy = Math.max(0, currentEnergy - (next.energyConsumptionWalk() * getDiseaseLevel()));
            return nextPos;
        } else {
            System.out.println("Cannot move to: " + next);
        }
        return getPosition();
    }

    public void update(long now) {
        updateDiseaseLevel();
        if (moveRequested) {
            move(direction);
        } else {
            if (currentEnergy < 100 && now - lastEnergyRegenTime >= 1000000000) {
                currentEnergy++;
                lastEnergyRegenTime = now;
                setModified(true);
            }
        }
        moveRequested = false;
        if(carotsCount == 0) {
            carotsLeft = false;
        }
    }

    public void hurt(int damage) {
        currentEnergy -= damage;

        if (currentEnergy <= 0) {
            currentEnergy = 0;
            game.setGameOver(true);
        }
    }

    public void setInsecticideCount(int count){
        insecticideCount = Math.min(200, insecticideCount + count);
    }

    public void hurt() {
        hurt(1);
    }

    public Direction getDirection() {
        return direction;
    }

    public void setPosition(Position position) {
        super.setPosition(position);
        game.world().getGrid().get(position).pickUpBy(this);
        setModified(true);
    }
    public int getInsecticideCount() {
        return insecticideCount;
    }
    public int getDiseaseLevel() {
        return diseaseLevel;
    }

    public void addInsecticide(int amount) {
        this.insecticideCount = Math.min(this.insecticideCount + amount, 200);
    }

    public Game getGame(){
        return this.game;
    }

    public boolean isGameWon() {
        return gameWon;
    }

    public void setGameWon(boolean value) {
        this.gameWon = value;
    }

    public void resetDiseaseLevel() {
        diseaseLevel = 1;
    }

    public int  getCurrentEnergy() {
        return  currentEnergy;
    }

    public void setCurrentEnergy(int energy){
        currentEnergy=energy;
    }

    public int getCarotsCount(){
        return carotsCount;
    }

    public void getTotalCarrots(int totalCarrots) { this.carotsCount = totalCarrots; }

    public void setCarotsCount(int carotsCount){
        this.carotsCount += carotsCount;
    }

    public void useInsecticide() {
        Position currentPosition = getPosition();

        for (Wasp wasp : game.getWasps()) {
            if (wasp.getPosition().equals(currentPosition)) {
                if (insecticideCount > 0) {
                    setInsecticideCount(-1);
                    game.removeWasp(wasp);
                }
                return;
            }
        }

        for (Hornet hornet : game.getHornets()) {
            if (hornet.getPosition().equals(currentPosition)) {
                if (insecticideCount >= 2) {
                    setInsecticideCount(-2);
                    game.removeHornet(hornet);
                }
                return;
            }
        }
    }
    public boolean checkVictory(Gardener gardener) {
        for (GameObject obj : game.world().getGrid().values()) {
            if (obj instanceof Decor) {
                if (obj instanceof Hedgehog) {
                    if (obj.getPosition().equals(gardener.getPosition())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }


}


