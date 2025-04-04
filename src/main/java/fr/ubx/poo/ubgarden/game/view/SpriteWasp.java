package fr.ubx.poo.ubgarden.game.view;

import fr.ubx.poo.ubgarden.game.Direction;
import fr.ubx.poo.ubgarden.game.go.GameObject;
import fr.ubx.poo.ubgarden.game.go.personage.Wasp;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

public class SpriteWasp extends Sprite{
    public SpriteWasp(Pane layer, Image image, GameObject gameObject) {
        super(layer, image, gameObject);
        updateImage();
    }

    @Override
    public void updateImage() {
        Wasp nestWasp = (Wasp) getGameObject();
        Image image = getImage(nestWasp.getDirection());
        setImage(image);
    }

    public Image getImage(Direction direction) {
        return ImageResourceFactory.getInstance().getNestWasp(direction);
    }
}
