package fr.ubx.poo.ubgarden.game.go.decor;

import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;
import fr.ubx.poo.ubgarden.game.go.personage.Hornet;

public class OpenedDoor extends Decor{
    public OpenedDoor(Position position) {
        super(position);
    }
    @Override
    public boolean walkableBy(Gardener gardener) {
        return true;
    }

    @Override
    public boolean hasObstacle() {
        return false;
    }
}
