/*
 * Copyright (c) 2020. Laurent Réveillère
 */

package fr.ubx.poo.ubgarden.game.go.decor;

import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;
import fr.ubx.poo.ubgarden.game.go.personage.Hornet;
import fr.ubx.poo.ubgarden.game.go.personage.Wasp;

public class Tree extends Decor {
    public Tree(Position position) {
        super(position);
    }

    @Override
    public boolean walkableBy(Gardener gardener) {
        boolean canWalk = gardener.canWalkOn(this);
        System.out.println("Checking if Gardener can walk on Tree: " + canWalk); // Debug
        return canWalk; // Le jardinier ne peut pas marcher sur un arbre
    }

    @Override
    public boolean hasObstacle() {
        return false;
    }

    @Override
    public boolean walkableBy(Wasp wasp) {
        return false;
    }

    @Override
    public boolean walkableBy(Hornet hornet) {
        return false;
    }
}