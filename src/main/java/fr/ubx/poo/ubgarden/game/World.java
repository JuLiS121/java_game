package fr.ubx.poo.ubgarden.game;

import fr.ubx.poo.ubgarden.game.go.bonus.Bonus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public class World {
    private final java.util.Map<Integer, Map> grids = new HashMap<>();
    private final java.util.Map<Integer, List<Bonus>> levelBonuses = new HashMap<>();
    private final java.util.Map<Integer, Level> levels = new HashMap<>();

    private int currentLevel = 1;

    public World(int levels) {

        if (levels < 1) throw new IllegalArgumentException("Levels must be greater than 1");


    }


    public int currentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int currentLevel) {
        this.currentLevel = currentLevel;
    }

    public Map getGrid(int level) {
        return grids.get(level);
    }

    public Map getGrid() {
        return getGrid(currentLevel);
    }
    public Level getLevel(int index ){
        return levels.get(index);
    }
    public void put(int level, Map grid) {
        this.grids.put(level, grid);
        this.levelBonuses.put(level, new ArrayList<>());
    }


    public boolean isInside(Position position) {
        return position.x() >= 0 && position.x() < getGrid().width() &&
                position.y() >= 0 && position.y() < getGrid().height() - 1;
    }
    public void addBonus(int level, Bonus bonus) {
        if (!levelBonuses.containsKey(level)) {
            levelBonuses.put(level, new ArrayList<>());
        }
        levelBonuses.get(level).add(bonus);
    }
    public List<Bonus> getBonuses(int level) {
        return levelBonuses.getOrDefault(level, new ArrayList<>());
    }
    public Bonus getBonus(Position position) {
        List<Bonus> bonuses = getBonuses(position.level());
        for (Bonus bonus : bonuses) {
            if (bonus.getPosition().equals(position)) {
                return bonus;
            }
        }
        return null;
    }

}



