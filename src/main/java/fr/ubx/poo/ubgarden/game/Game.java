package fr.ubx.poo.ubgarden.game;

import fr.ubx.poo.ubgarden.game.go.bonus.Bonus;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;
import fr.ubx.poo.ubgarden.game.go.personage.Hornet;
import fr.ubx.poo.ubgarden.game.go.personage.Wasp;
import fr.ubx.poo.ubgarden.game.view.Sprite;
import fr.ubx.poo.ubgarden.game.view.SpriteWasp;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;


public class Game {
    private final List<Bonus> bonuses = new ArrayList<>();

    private final Configuration configuration;
    private final World world;
    private final Gardener gardener;
    //private final NestWasp nestWasp;
    private final Hornet hornet;
    private final Wasp wasp;
    private List<Wasp> wasps = new ArrayList<>();
    private double waspMoveFrequency = 1.0;
    private boolean switchLevelRequested = false;
    private int switchLevel;
    private boolean gameOver = false;
    private List<Sprite> sprites = new ArrayList<>();


    public Game(World world, Configuration configuration, Position gardenerPosition,Position hornetPosition,Position waspPosition) {
        this.configuration = configuration;
        this.world = world;
        gardener = new Gardener(this, gardenerPosition);
        hornet = new Hornet(this, hornetPosition);
        wasp = new Wasp(this, waspPosition);

    }

    public Configuration configuration() {
        return configuration;
    }

    public Gardener getGardener() {
        return this.gardener;
    }
    public Hornet getHornet() {
        return this.hornet;
    }
    public Wasp getWasp() {
        return this.wasp;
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

    public void clearSwitchLevel() {
        switchLevelRequested = false;
    }

    public void addWasp(Wasp wasp) {
        wasps.add(wasp);
    }
    public void addBonus(Bonus bonus) {
        bonuses.add(bonus);
    }

    // Méthode pour obtenir tous les bonus
    public List<Bonus> getBonuses() {
        return bonuses;
    }

    public int getWaspMoveFrequency() {
        return 1;
    }

    public World getWorld() {
        return world;
    }

    public List<Wasp> getWasps() {
        return wasps;
    }



    public void removeWasp(Wasp wasp) {
        sprites.removeIf(sprite -> sprite instanceof SpriteWasp && ((SpriteWasp) sprite).getWasp() == wasp);
    }





    public void setWaspMoveFrequency(double frequency) {
        this.waspMoveFrequency = frequency;
    }
}



