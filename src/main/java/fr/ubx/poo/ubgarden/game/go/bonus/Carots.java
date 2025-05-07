package fr.ubx.poo.ubgarden.game.go.bonus;

import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.decor.Decor;
import fr.ubx.poo.ubgarden.game.go.decor.OpenedDoor;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;

public class Carots extends Bonus{
    public Carots(Position position, Decor decor) {
        super(position, decor);
    }

    @Override
    public void pickUpBy(Gardener gardener) {
        gardener.setCarotsCount(1);
        gardener.getGame().getCurrentLevel().carrotCollected();
        remove();
        boolean allCollected = true;
        for (Bonus b : gardener.getGame().getWorld().getBonuses(gardener.getPosition().level())) {
            if (b instanceof Carots) {
                allCollected = false;
                break;
            }
        }

        if (allCollected) {
            System.out.println("Toutes les carottes ont été ramassées !");

            Position doorPos = new Position(gardener.getPosition().level(), 17, 0);

            gardener.getGame().getWorld().getGrid().set(doorPos, new OpenedDoor(doorPos));

        }
    }
}
