package fr.ubx.poo.ubgarden.game.view;

import fr.ubx.poo.ubgarden.game.Direction;
import fr.ubx.poo.ubgarden.game.go.GameObject;
import fr.ubx.poo.ubgarden.game.go.personage.Wasp;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

public class SpriteWasp extends Sprite{
    private  Wasp wasp;
    public SpriteWasp(Pane layer,  Wasp wasp) {
        super(layer, null, wasp);
        updateImage();
    }

    @Override
    public void updateImage() {
        Wasp Wasp = (Wasp) getGameObject();
        Image image = getImage(Wasp.getDirection());
        setImage(image);
    }
    public Wasp getWasp() {
        return this.wasp;
    }

    public Image getImage(Direction direction) {
        return ImageResourceFactory.getInstance().getWasp(direction);
    }
}


