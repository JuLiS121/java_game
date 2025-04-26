package fr.ubx.poo.ubgarden.game.launcher;

import static fr.ubx.poo.ubgarden.game.launcher.MapEntity.*;

public class MapLevelStart extends MapLevel {
    private final String fileCode;
    private final int width;
    private final int height;
    private final char[][] levelChars;

    public MapLevelStart(String fileCode) {
        super(getWidth(fileCode), getHeight(fileCode));
        this.fileCode = fileCode;
        this.width = getWidth(fileCode);
        this.height = getHeight(fileCode);
        this.levelChars = parseFileCode(fileCode);
        fillGrid();
    }

    private static int getWidth(String fileCode) {
        String[] rows = fileCode.split("x");
        return rows[0].length();
    }

    private static int getHeight(String fileCode) {
        String[] rows = fileCode.split("x");
        return rows.length;
    }

    private char[][] parseFileCode(String code) {
        String[] rows = code.split("x");
        char[][] map = new char[height][width];
        for (int j = 0; j < height; j++) {
            String row = rows[j];
            for (int i = 0; i < width; i++) {
                map[j][i] = row.charAt(i);
            }
        }
        return map;
    }

    private void fillGrid() {
        for (int j = 0; j < height; j++) {
            for (int i = 0; i < width; i++) {
                char c = levelChars[j][i];
                if (c == '-' || c == '+') {
                    c = 'F';
                }
                set(i, j, fromCode(c)); // Otherwise set normally
            }
        }
    }


}
