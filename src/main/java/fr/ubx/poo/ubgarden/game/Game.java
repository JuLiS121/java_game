package fr.ubx.poo.ubgarden.game;

import fr.ubx.poo.ubgarden.game.go.GameObject;
import fr.ubx.poo.ubgarden.game.go.bonus.Bonus;
import fr.ubx.poo.ubgarden.game.go.bonus.Carots;
import fr.ubx.poo.ubgarden.game.go.decor.Hedgehog;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;
import fr.ubx.poo.ubgarden.game.go.personage.Hornet;
import fr.ubx.poo.ubgarden.game.go.personage.Wasp;
import fr.ubx.poo.ubgarden.game.view.Sprite;
import fr.ubx.poo.ubgarden.game.view.SpriteHornet;
import fr.ubx.poo.ubgarden.game.view.SpriteWasp;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;


public class Game {
    private final List<Bonus> bonuses = new ArrayList<>();
    private final List<GameObject> characters = new ArrayList<>();
    private final Configuration configuration;
    private final World world;
    private final Gardener gardener;
    private List<Wasp> wasps = new ArrayList<>();
    private List<Hornet> hornets = new ArrayList<>();
    private double waspMoveFrequency = 1.0;
    private double hornetMoveFrequency = 0.5;
    private boolean switchLevelRequested = false;
    private int switchLevel;
    private boolean gameOver = false;
    private List<Sprite> sprites = new ArrayList<>();


    public Game(World world, Configuration configuration, Position gardenerPosition) {
        this.configuration = configuration;
        this.world = world;
        gardener = new Gardener(this, gardenerPosition);
    }

    public Configuration configuration() {
        return configuration;
    }

    public Gardener getGardener() {
        return this.gardener;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public World world() {
        return world;
    }

    public boolean isSwitchLevelRequested() {
        return switchLevelRequested;
    }

    public int getSwitchLevel() {
        return switchLevel;
    }

    public void requestSwitchLevel(int level) {
        this.switchLevel = level;
        switchLevelRequested = true;
    }
    public Level getCurrentLevel(){
        return (Level) world.getGrid();
    }
    public void clearSwitchLevel() {
        switchLevelRequested = false;
    }

    public void addWasp(Wasp wasp) {
        wasps.add(wasp);
    }
    public void addHornet(Hornet hornet) {
        hornets.add(hornet);
    }
    public void addBonus(Bonus bonus) {
        bonuses.add(bonus);
    }

    public List<Bonus> getBonuses() {
        return bonuses;
    }

    public double getWaspMoveFrequency() {
        return waspMoveFrequency;
    }

    public double getHornetMoveFrequency() {
        return hornetMoveFrequency;
    }

    public World getWorld() {
        return world;
    }

    public List<Wasp> getWasps() {
        return wasps;
    }

    public List<Hornet> getHornets() {
        return hornets;
    }

    public void removeWasp(Wasp wasp) {
        sprites.removeIf(sprite -> sprite instanceof SpriteWasp && ((SpriteWasp) sprite).getWasp() == wasp);
    }
    public List<GameObject> getCharacters() {
        return characters;
    }


    public void removeHornet(Hornet hornet) {
        sprites.removeIf(sprite -> sprite instanceof SpriteHornet && ((SpriteHornet) sprite).getHornet() == hornet);
    }

    public void setWaspMoveFrequency(double frequency) {
        this.waspMoveFrequency = frequency;
    }

    public void setHornetMoveFrequency(double frequency) {
        this.hornetMoveFrequency = frequency;
    }






}



