package fr.ubx.poo.ubgarden.game;

import fr.ubx.poo.ubgarden.game.go.GameObject;
import fr.ubx.poo.ubgarden.game.go.bonus.*;
import fr.ubx.poo.ubgarden.game.go.decor.*;
import fr.ubx.poo.ubgarden.game.go.decor.ground.Grass;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;
import fr.ubx.poo.ubgarden.game.go.personage.Hornet;
import fr.ubx.poo.ubgarden.game.go.personage.Wasp;
import fr.ubx.poo.ubgarden.game.launcher.MapEntity;
import fr.ubx.poo.ubgarden.game.launcher.MapLevel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;


public class Level implements Map {

    private final int level;
    private final int width;
    private boolean gameWon = false;
    private final int height;
    private int totalCarots = 0;
    private Position nextLevelDoorPosition;
    private final MapLevel entities;

    private final java.util.Map<Position, Decor> decors = new HashMap<>();
    private final List<GameObject> characters = new ArrayList<>();

    public Position getNextLevelDoorPosition() {
        return nextLevelDoorPosition;
    }

    public Level(Game game, int level, MapLevel entities) {
        this.level = level;
        this.width = entities.width();
        this.height = entities.height();
        this.entities = entities;

        game.getGardener().getTotalCarrots(totalCarots);

        for (int i = 0; i < width; i++)
            for (int j = 0; j < height; j++) {
                Position position = new Position(level, i, j);
                MapEntity mapEntity = entities.get(i, j);
                switch (mapEntity) {
                    case Grass:
                        decors.put(position, new Grass(position));
                        break;
                    case Tree:
                        decors.put(position, new Tree(position));
                        break;
                    case Flowers:
                        decors.put(position, new Flowers(position));
                        break;
                    case Land:
                        decors.put(position, new Land(position));
                        break;
                    case Hedgehog:
                        decors.put(position, new Hedgehog(position));
                        break;
                    case DoorNextClosed: {
                        decors.put(position, new ClosedDoor(position));
                        nextLevelDoorPosition = position;
                        break;
                    }
                    case DoorNextOpened:
                        decors.put(position, new OpenedDoor(position));
                        break;
                    case Apple: {
                        Decor grass = new Grass(position);
                        grass.setBonus(new EnergyBoost(position, grass));
                        decors.put(position, grass);
                        break;
                    }
                    case Carrots: {
                        Decor land = new Land(position);
                        land.setBonus(new Carots(position, land));
                        decors.put(position, land);
                        totalCarots++;
                        if (!game.getGardener().getCarotsLeft()) {
                            openDoorToNextLevel();
                        }
                        break;

                    }
                    case NestHornet: {
                        decors.put(position, new NestHornet(game,position));
                        break;
                    }
                    case NestWasp: {
                        decors.put(position, new NestWasp(game,position));
                        break;
                    }
                    case PoisonedApple: {
                        Decor grass = new Grass(position);
                        grass.setBonus(new PoisonedApple(position, grass));
                        decors.put(position, grass);
                        break;
                    }
                    case Insecticide: {
                        Decor grass = new Grass(position);
                        grass.setBonus(new Insecticide(position, grass));
                        decors.put(position, grass);
                        break;
                    }
                    case Hornet: {
                        characters.add(new Hornet(game, position));
                        break;
                    }
                    case Wasp: {
                        characters.add(new Wasp(game, position));
                        break;
                    }

                    default:
                        throw new RuntimeException("EntityCode " + mapEntity.name() + " not processed");
                }
            }
    }

    @Override
    public int width() {
        return this.width;
    }

    @Override
    public int height() {
        return this.height;
    }

    public Decor get(Position position) {
        return decors.get(position);
    }

    public Collection<Decor> values() {
        return decors.values();
    }


    @Override
    public boolean inside(Position position) {
        return true;
    }

    @Override
    public void set(Position position, Decor decor) {

    }

    public Hedgehog getHedgehog() {
        for (GameObject object : characters) {
            if (object instanceof Hedgehog) {
                return (Hedgehog) object;
            }
        }
        return null;
    }

    public boolean checkVictory(Gardener gardener) {
        Hedgehog hedgehog = getHedgehog();
        if (hedgehog != null && gardener.getPosition().equals(hedgehog.getPosition())) {
            gameWon = true;
            return true;
        }
        return false;
    }

    public boolean isGameWon() {
        return gameWon;
    }

    public boolean checkDefeat(Gardener gardener) {
        for (GameObject object : characters) {
            if ((object instanceof Hornet || object instanceof Wasp) && object.getPosition().equals(gardener.getPosition())) {
                return true;
            }
        }
        return false;
    }

    public void openDoor(){
            openDoorToNextLevel();
}
    public void openDoorToNextLevel() {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (entities.get(i, j) == MapEntity.DoorNextClosed) {
                    entities.set(i, j, MapEntity.DoorNextOpened);
                    System.out.println("La porte s'est ouverte !");
                }
            }
        }
    }

    public void carrotCollected() {
        if (totalCarots > 0) {
            totalCarots--;
            if (totalCarots == 0) {
                openDoorToNextLevel();
            }
        }
    }
}


