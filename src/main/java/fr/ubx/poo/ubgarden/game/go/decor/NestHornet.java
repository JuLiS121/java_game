package fr.ubx.poo.ubgarden.game.go.decor;

import fr.ubx.poo.ubgarden.game.Direction;
import fr.ubx.poo.ubgarden.game.Game;
import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.personage.Hornet;

import java.util.ArrayList;
import java.util.List;

public class NestHornet extends Decor {
    private final Game game;
    private long lastSpawnTime = 0;
    private static final long SPAWN_FREQUENCY = 10000000000L;
    public NestHornet(Game game,Position position) {
        super(position);
        this.game = game;
    }

    @Override
    public void update(long now) {
        if (now - lastSpawnTime > SPAWN_FREQUENCY) {
            spawnHornet();
            lastSpawnTime = now;
        }
    }

    private void spawnHornet() {
        // Chercher une position libre adjacente au nid
        for (Direction direction : Direction.values()) {
            Position spawnPos = direction.nextPosition(getPosition());

            if (isValidSpawnPosition(spawnPos)) {
                // Créer une nouvelle guêpe
                Hornet newHornet = new Hornet(game, spawnPos);
                game.getHornets().add(newHornet);
                return;
            }
        }
    }

    private boolean isValidSpawnPosition(Position position) {
        if (!game.world().isInside(position)) {
            return false;
        }

        // Vérifier s'il n'y a pas d'obstacle à cette position
        var decor = game.world().getGrid().get(position);
        return decor == null || !decor.hasObstacle();
    }

    @Override
    public boolean hasObstacle() {
        return true;
    }
}