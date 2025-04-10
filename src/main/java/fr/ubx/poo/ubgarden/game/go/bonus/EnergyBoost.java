/*
 * Copyright (c) 2020. Laurent Réveillère
 */

package fr.ubx.poo.ubgarden.game.go.bonus;

import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.decor.Decor;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;

public class EnergyBoost extends Bonus {

    public EnergyBoost(Position position, Decor decor) {
        super(position, decor);
    }

    @Override
    public void pickUpBy(Gardener gardener) {
        int boost = 50;
        gardener.setCurrentEnergy(Math.min(gardener.getEnergy(),gardener.getCurrentEnergy() + boost));
        gardener.resetDiseaseLevel();
        remove();
    }
}
