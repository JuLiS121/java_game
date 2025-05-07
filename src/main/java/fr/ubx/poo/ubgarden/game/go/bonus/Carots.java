package fr.ubx.poo.ubgarden.game.go.bonus;

import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.decor.Decor;
import fr.ubx.poo.ubgarden.game.go.decor.OpenedDoor;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;

public class Carots extends Bonus {
    public Carots(Position position, Decor decor) {
        super(position, decor);
    }

    @Override
    public void pickUpBy(Gardener gardener) {
        gardener.setCarotsCount(1); // Add 1 to the number of collected carrots
        gardener.getGame().getCurrentLevel().carrotCollected(); // Decrement remaining carrots in the level
        remove(); // Remove the carrot from the map

        // If there are no more carrots left, open the door
        if (!gardener.getCarotsLeft()) {
            Position doorPos = gardener.getGame().getCurrentLevel().getNextLevelDoorPosition();
            if (doorPos != null) {
                gardener.getGame().getWorld().getGrid().set(doorPos, new OpenedDoor(doorPos));
            } else {
                System.out.println("Erreur : Position de la porte introuvable.");
            }
        }
    }
}
