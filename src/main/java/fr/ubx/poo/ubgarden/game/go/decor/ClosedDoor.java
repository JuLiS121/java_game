package fr.ubx.poo.ubgarden.game.go.decor;

import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;
import fr.ubx.poo.ubgarden.game.go.personage.Wasp;

public class ClosedDoor extends Decor{
    public ClosedDoor(Position position) {
        super(position);
    }

    @Override
    public boolean hasObstacle() {
        return false;
    }
    public boolean walkableBy(Gardener gardener) {
        return false;
    }

    @Override
    public boolean walkableBy(Wasp wasp) {
        return false;
    }
}
