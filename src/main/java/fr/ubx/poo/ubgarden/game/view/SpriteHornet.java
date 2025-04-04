package fr.ubx.poo.ubgarden.game.view;

import fr.ubx.poo.ubgarden.game.Direction;
import fr.ubx.poo.ubgarden.game.go.GameObject;
import fr.ubx.poo.ubgarden.game.go.personage.Hornet;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

public class SpriteHornet extends Sprite{
    public SpriteHornet(Pane layer, Image image, GameObject gameObject) {
        super(layer, image, gameObject);
        updateImage();
    }

    @Override
    public void updateImage() {
        Hornet nestHornet = (Hornet) getGameObject();
        Image image = getImage(nestHornet.getDirection());
        setImage(image);
    }

    public Image getImage(Direction direction) {
        return ImageResourceFactory.getInstance().getNestHornet(direction);
    }
}
