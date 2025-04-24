package fr.ubx.poo.ubgarden.game.go.decor;

import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.decor.ground.Grass;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;
import fr.ubx.poo.ubgarden.game.go.personage.Wasp;

public class Flowers extends Decor{
    public Flowers(Position position) {
        super(position);
    }

    @Override
    public boolean walkableBy(Gardener gardener) {
        return false;
    }

    @Override
    public boolean hasObstacle() {
        return false;
    }

    @Override
    public boolean walkableBy(Wasp wasp) {
        return false;
    }


}
