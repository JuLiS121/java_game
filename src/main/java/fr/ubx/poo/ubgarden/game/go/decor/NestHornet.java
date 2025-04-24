package fr.ubx.poo.ubgarden.game.go.decor;

import fr.ubx.poo.ubgarden.game.Direction;
import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;
import fr.ubx.poo.ubgarden.game.go.personage.Hornet;
import fr.ubx.poo.ubgarden.game.go.personage.Wasp;
import javafx.scene.layout.Pane;

import java.util.Optional;


public class NestHornet extends Decor{
    private final Pane layer = new Pane();

    private long lastSpawnTime = 0;
    private final long SPAWN_INTERVAL = 10000;
    public NestHornet(Position position) {
        super(position);
        lastSpawnTime = System.currentTimeMillis();
    }

    @Override
    public boolean walkableBy(Gardener gardener) {
        return false;
    }


    @Override
    public boolean hasObstacle() {
        return false;
    }

    public Optional<Hornet> maybeSpawnHornet() {
        long now = System.currentTimeMillis();
        if (now - lastSpawnTime >= SPAWN_INTERVAL) {
            lastSpawnTime = now;

            Position hornetPosition = Direction.random().nextPosition(new Position(1,1,1),2);
            Hornet newHornet = new Hornet(game, hornetPosition);

            return Optional.of(newHornet);



        }

        return Optional.empty();
    }
}
