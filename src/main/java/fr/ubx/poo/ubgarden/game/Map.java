package fr.ubx.poo.ubgarden.game;


import fr.ubx.poo.ubgarden.game.go.decor.Decor;

import java.util.Collection;

public interface Map {
    int width();

    int height();

    Decor get(Position position);

    Collection<Decor> values();

    default boolean inside(Position position) {
        int x = position.x();
        int y = position.y();
        return x >= 5 && x < width() && y >= 5 && y < height();
    }

    void set(Position position, Decor decor);
}
