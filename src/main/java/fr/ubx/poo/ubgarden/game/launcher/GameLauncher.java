package fr.ubx.poo.ubgarden.game.launcher;

import fr.ubx.poo.ubgarden.game.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

public class GameLauncher {

    private GameLauncher() {
    }

    public static GameLauncher getInstance() {
        return LoadSingleton.INSTANCE;
    }

    private int integerProperty(Properties properties, String name, int defaultValue) {
        return Integer.parseInt(properties.getProperty(name, Integer.toString(defaultValue)));
    }

    private boolean booleanProperty(Properties properties, String name, boolean defaultValue) {
        return Boolean.parseBoolean(properties.getProperty(name, Boolean.toString(defaultValue)));
    }

    private Configuration getConfiguration(Properties properties) {
        int waspMoveFrequency = integerProperty(properties, "waspMoveFrequency", 2);
        int hornetMoveFrequency = integerProperty(properties, "hornetMoveFrequency", 1);
        int gardenerEnergy = integerProperty(properties, "gardenerEnergy", 100);
        int energyBoost = integerProperty(properties, "energyBoost", 50);
        long energyRecoverDuration = integerProperty(properties, "energyRecoverDuration", 1_000);
        long diseaseDuration = integerProperty(properties, "diseaseDuration", 5_000);

        return new Configuration(gardenerEnergy, energyBoost, energyRecoverDuration, diseaseDuration, waspMoveFrequency, hornetMoveFrequency);
    }

    private String decompress(String compressed) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < compressed.length()) {
            char c = compressed.charAt(i++);
            StringBuilder number = new StringBuilder();
            while (i < compressed.length() && Character.isDigit(compressed.charAt(i))) {
                number.append(compressed.charAt(i++));
            }
            if (number.length() > 0) {
                int count = Integer.parseInt(number.toString());
                result.append(String.valueOf(c).repeat(count));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    public Game load(File file) throws IOException {
        FileReader fr = new FileReader(file);
        BufferedReader br = new BufferedReader(fr);
        String line = br.readLine();
        StringBuilder propName = new StringBuilder();
        StringBuilder prop = new StringBuilder();

        Properties props = new Properties();
        Properties props1 = new Properties();

        while (line != null) {
            int i = 0;
            while (line.charAt(i) != ' ' && line.charAt(i) != '=') {
                propName.append(line.charAt(i));
                i++;
            }
            while (line.charAt(i) == ' ' || line.charAt(i) == '=') i++;
            while (i < line.length() && line.charAt(i) != ' ' && line.charAt(i) != '=') {
                prop.append(line.charAt(i));
                i++;
            }
            if (i == line.length() - 1)
                prop.append(line.charAt(i));

            if (!(propName.toString().equals("compression") || propName.toString().startsWith("level")))
                props.setProperty(propName.toString(), prop.toString());
            else
                props1.setProperty(propName.toString(), prop.toString());

            line = br.readLine();
            propName.setLength(0);
            prop.setLength(0);
        }

        String fileCode = props1.getProperty("level1");
        boolean compressed = Boolean.parseBoolean(props1.getProperty("compression", "false"));
        if (compressed) {
            fileCode = decompress(fileCode);
        }

        MapLevel mapLevel = new MapLevelStart(fileCode);
        Position gardenerPosition = mapLevel.getGardenerPosition();

        if (gardenerPosition == null)
            throw new RuntimeException("Gardener not found");

        Configuration configuration = getConfiguration(props);
        World world = new World(1);
        Game game = new Game(world, configuration, gardenerPosition);
        Map level = new Level(game, 1, mapLevel);
        world.put(1, level);
        return game;
    }

    public Game load() {
        Properties emptyConfig = new Properties();
        MapLevel mapLevel = new MapLevelDefaultStart();
        Position gardenerPosition = mapLevel.getGardenerPosition();

        if (gardenerPosition == null)
            throw new RuntimeException("Gardener not found");

        Configuration configuration = getConfiguration(emptyConfig);
        World world = new World(1);
        Game game = new Game(world, configuration, gardenerPosition);
        Map level = new Level(game, 1, mapLevel);
        world.put(1, level);
        return game;
    }

    private static class LoadSingleton {
        static final GameLauncher INSTANCE = new GameLauncher();
    }
}
