package fr.ubx.poo.ubgarden.game.go.personage;

import fr.ubx.poo.ubgarden.game.Direction;
import fr.ubx.poo.ubgarden.game.Game;
import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.GameObject;
import fr.ubx.poo.ubgarden.game.go.Movable;
import fr.ubx.poo.ubgarden.game.go.PickupVisitor;
import fr.ubx.poo.ubgarden.game.go.WalkVisitor;

public class Hornet extends GameObject implements Movable, PickupVisitor, WalkVisitor {
    private Direction direction;
    private boolean moveRequested = false;

    public Hornet(Game game, Position position) {
        super(game, position);
        this.direction = Direction.DOWN;
    }

    public void requestMove(Direction direction) {
        if (direction != this.direction) {
            this.direction = direction;
            setModified(true);
        }
        moveRequested = true;
    }

    @Override
    public boolean canMove(Direction direction) {
        return false;
    }

    @Override
    public Position move(Direction direction) {
        return null;
    }

    public Direction getDirection() {
        return direction;
    }

}
