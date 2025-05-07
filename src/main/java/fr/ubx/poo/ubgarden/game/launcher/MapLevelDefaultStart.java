package fr.ubx.poo.ubgarden.game.launcher;


import static fr.ubx.poo.ubgarden.game.launcher.MapEntity.*;

public class MapLevelDefaultStart extends MapLevel {


    private final static int width = 18;
    private final static int height = 8;
    private final MapEntity[][] level1 = {
            {Grass, Grass, Grass, Grass, Carrots, Carrots, Carrots, Carrots, Grass, Grass, Grass, Grass, Grass, Grass, Grass, Grass, Grass, DoorNextClosed},
            {Insecticide, Gardener, Grass, Grass, Carrots, Carrots, Carrots, Carrots, Flowers, Tree, Grass, Grass, Grass, Tree, Tree, Grass, Grass, Grass},
            {Grass, Grass, Grass, Grass, Land, Land, Land, Land, PoisonedApple, Grass, Grass, Grass, Grass, Grass, Tree, Grass, Grass,Tree},
            {Grass, Grass, Grass, Grass, Grass, Grass, Grass, Grass, Grass, Grass, Grass, Apple, Grass, Grass, Tree, Grass, Grass, Grass},
            {PoisonedApple, Tree, Grass, Grass, Grass, PoisonedApple, Grass, Grass, Grass, Flowers, Grass, Grass, Flowers, Grass, Grass, Flowers, Apple, Grass},
            {Grass, Tree, Tree, Tree, Grass, Grass, Carrots, Carrots, Carrots, Grass, Grass, Grass, Flowers, Grass, Grass, Flowers, Grass, Grass},
            {Grass, Grass, Grass, Tree, Grass, Grass, Carrots, Carrots, Carrots, NestHornet, NestWasp, Insecticide, Flowers, Flowers, Flowers, Flowers, Grass, Grass},
            {Grass, Tree, Grass, Tree, Grass, Grass, Carrots, Carrots, Carrots, Grass, Grass, Grass, Grass, Grass, Grass, Grass, Grass, Hedgehog}
    };

    public MapLevelDefaultStart() {
        super(width, height);
        for (int i = 0; i < width; i++)
            for (int j = 0; j < height; j++)
                set(i, j, level1[j][i]);
    }

    public void openDoor() {
        // Parcours toute la grille pour trouver la porte fermée
        for (int i = 0; i < width(); i++) {
            for (int j = 0; j < height(); j++) {
                if (get(i, j) == MapEntity.DoorNextClosed) {
                    set(i, j, MapEntity.DoorNextOpened);
                    System.out.println("La porte s'est ouverte !");
                    return; // Dès qu'on trouve la porte, on s'arrête
                }
            }
        }
    }
}