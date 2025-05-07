/*
 * Copyright (c) 2020. Laurent Réveillère
 */

package fr.ubx.poo.ubgarden.game.engine;

import fr.ubx.poo.ubgarden.game.Direction;
import fr.ubx.poo.ubgarden.game.Game;
import fr.ubx.poo.ubgarden.game.Position;
import fr.ubx.poo.ubgarden.game.go.GameObject;
import fr.ubx.poo.ubgarden.game.go.bonus.Bonus;
import fr.ubx.poo.ubgarden.game.go.bonus.Carots;
import fr.ubx.poo.ubgarden.game.go.bonus.Insecticide;
import fr.ubx.poo.ubgarden.game.go.decor.Decor;
import fr.ubx.poo.ubgarden.game.go.decor.ground.Grass;
import fr.ubx.poo.ubgarden.game.go.personage.Gardener;
import fr.ubx.poo.ubgarden.game.go.personage.Hornet;
import fr.ubx.poo.ubgarden.game.go.personage.Wasp;
import fr.ubx.poo.ubgarden.game.view.*;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.*;
import java.util.Random;


public final class GameEngine {

    private static AnimationTimer gameLoop;
    private final Game game;
    private final Gardener gardener;
    private long lastWaspCreationTime = 0;
    private long lastHornetCreationTime = 0;

    private final List<Wasp> wasps = new ArrayList<>();

    private final List<Hornet> hornets = new ArrayList<>();


    private final List<Sprite> sprites = new LinkedList<>();
    private final Set<Sprite> cleanUpSprites = new HashSet<>();

    private final Scene scene;

    private StatusBar statusBar;

    private final Pane rootPane = new Pane();
    private final Group root = new Group();
    private final Pane layer = new Pane();
    private Input input;

    public GameEngine(Game game, Scene scene) {
        this.game = game;
        this.scene = scene;
        this.gardener = game.getGardener();

        initialize();
        buildAndSetGameLoop();
    }

    public Pane getRoot() {
        return rootPane;
    }

    private void initialize() {
        int height = game.world().getGrid().height();
        int width = game.world().getGrid().width();
        int sceneWidth = width * ImageResource.size;
        int sceneHeight = height * ImageResource.size;
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/css/application.css")).toExternalForm());
        input = new Input(scene);

        root.getChildren().clear();
        root.getChildren().add(layer);
        statusBar = new StatusBar(root, sceneWidth, sceneHeight);

        rootPane.getChildren().clear();
        rootPane.setPrefSize(sceneWidth, sceneHeight + StatusBar.height);
        rootPane.getChildren().add(root);

        // Create sprites
        int currentLevel = game.world().currentLevel();

        for (var decor : game.world().getGrid().values()) {
            sprites.add(SpriteFactory.create(layer, decor));
            decor.setModified(true);
            var bonus = decor.getBonus();
            if (bonus != null) {
                sprites.add(SpriteFactory.create(layer, bonus));
                bonus.setModified(true);
            }
        }

        sprites.add(new SpriteGardener(layer, gardener));

        resizeScene(sceneWidth, sceneHeight);




    }

    void buildAndSetGameLoop() {
        gameLoop = new AnimationTimer() {
            public void handle(long now) {
                checkLevel();

                // Check keyboard actions
                processInput();

                // Do actions
                update(now);
                checkCollision();

                // Graphic update
                cleanupSprites();
                render();
                statusBar.update(game);
            }
        };
    }




    private void checkLevel() {
        if (game.isSwitchLevelRequested()) {
            int nextLevel = game.getSwitchLevel();
            Position doorPosition = new Position(nextLevel, 17, 0);

            if (game.getGardener().getPosition().equals(doorPosition)) {
                if(!game.getGardener().getCarotsLeft()){
                    game.world().getLevel(game.world().currentLevel()).openDoor();
                }

                // Change de niveau
                game.getWorld().setCurrentLevel(nextLevel);
                game.getGardener().setPosition(new Position(nextLevel, 18, 8));
                game.clearSwitchLevel();
                initialize();
            } else {
                System.out.println("Le jardinier n'est pas à la porte. Position: " + game.getGardener().getPosition());
            }
        }
    }

    private void checkCollision() {
        // Vérifier la présence d'une guêpe sur la position du jardinier
        Position gardenerPosition = gardener.getPosition();
        Iterator<Wasp> iterator = wasps.iterator();

        while (iterator.hasNext()) {
            Wasp wasp = iterator.next();
            if (wasp.getPosition().equals(gardenerPosition)) {
                if (gardener.getInsecticideCount() > 0) {
                    gardener.useInsecticide();
                    iterator.remove();
                    wasp.remove();
                    System.out.println("Guêpe tuée avec l'insecticide !");
                } else {
                    wasp.sting(gardener);
                    iterator.remove();
                }
                break;
            }
        }
        Iterator<Hornet> hornetIterator = game.getHornets().iterator();
        boolean hornetAtSamePosition = false;

        while (hornetIterator.hasNext()) {
            Hornet hornet = hornetIterator.next();

            if (hornet.getPosition().equals(gardener.getPosition())) {
                hornetAtSamePosition = true;

                if (gardener.getInsecticideCount() > 0) {
                    gardener.useInsecticide();
                    hornet.addInsecticideDamage(1);
                    hornet.sting(gardener);
                    if (hornet.getInsecticideDamage() >= 2) {
                        hornetIterator.remove();
                        hornet.remove();
                    }
                    break;
                }
            }
        }

    }

    private void processInput() {
        if (input.isExit()) {
            gameLoop.stop();
            Platform.exit();
            System.exit(0);
        } else if (input.isMoveDown()) {
            gardener.requestMove(Direction.DOWN);
        } else if (input.isMoveLeft()) {
            gardener.requestMove(Direction.LEFT);
        } else if (input.isMoveRight()) {
            gardener.requestMove(Direction.RIGHT);
        } else if (input.isMoveUp()) {
            gardener.requestMove(Direction.UP);
        }
        input.clear();
    }

    private void showMessage(String msg, Color color) {
        Text message = new Text(msg);
        message.setTextAlignment(TextAlignment.CENTER);
        message.setFont(new Font(60));
        message.setFill(color);

        StackPane pane = new StackPane(message);
        pane.setPrefSize(rootPane.getWidth(), rootPane.getHeight());
        rootPane.getChildren().clear();
        rootPane.getChildren().add(pane);

        new AnimationTimer() {
            public void handle(long now) {
                processInput();
            }
        }.start();
    }

    private void update(long now) {
        long currentTimeInSeconds = now / 1000000000;

        if (currentTimeInSeconds - lastWaspCreationTime >= 5) {
            createNewWasp();
            lastWaspCreationTime = currentTimeInSeconds;
        }

        if (currentTimeInSeconds - lastHornetCreationTime >= 10) {
            createNewHornet();
            lastHornetCreationTime = currentTimeInSeconds;
        }

        game.world().getGrid().values().forEach(decor -> decor.update(now));

        gardener.update(now);

        for (Wasp wasp : new ArrayList<>(game.getWasps())) {
            wasp.update(now);
        }

        for (Hornet hornet : new ArrayList<>(game.getHornets())) {
            hornet.update(now);
        }

        if (gardener.getEnergy() <= 0) {
            gameLoop.stop();
            showMessage("Perdu!", Color.RED);
        }
        if (gardener.checkVictory(gardener)) {
            gameLoop.stop();
            showMessage("Gagné !", Color.GREEN);
        }
    }
    private void createNewWasp() {
        Position fixedPosition = new Position(1, 9, 5);

        Wasp newWasp = new Wasp(game, fixedPosition);
        game.addWasp(newWasp);
        wasps.add(newWasp);

        newWasp.setModified(true);

        SpriteWasp spriteWasp = new SpriteWasp(layer, newWasp);
        sprites.add(spriteWasp);

        Position randomBombPosition = getRandomEmptyPosition();
        if (randomBombPosition != null) {
            Grass grass = new Grass(randomBombPosition);
            Insecticide insecticide = new Insecticide(randomBombPosition, grass);

            game.world().addBonus(game.world().currentLevel(), insecticide);

            Sprite insecticideSprite = SpriteFactory.create(layer, insecticide);
            sprites.add(insecticideSprite);

        }
    }

    private void createNewHornet() {
        Position fixedPosition = new Position(1, 5, 5);

        Hornet newHornet = new Hornet(game, fixedPosition);
        game.addHornet(newHornet);
        hornets.add(newHornet);

        newHornet.setModified(true);

        SpriteHornet spriteHornet = new SpriteHornet(layer, newHornet);
        sprites.add(spriteHornet);

        Position randomBombPosition = getRandomEmptyPosition();
        if (randomBombPosition != null) {
            Grass grass = new Grass(randomBombPosition);
            Insecticide insecticide = new Insecticide(randomBombPosition, grass);

            game.world().addBonus(game.world().currentLevel(), insecticide);

            Sprite insecticideSprite = SpriteFactory.create(layer, insecticide);
            sprites.add(insecticideSprite);

        }
    }

    private Position getRandomEmptyPosition() {
        Random rand = new Random();
        List<Position> emptyPositions = new ArrayList<>();

        int width = game.world().getGrid().width();
        int height = game.world().getGrid().height();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Position pos = new Position(1, x, y);

                if (game.world().getGrid().get(pos) instanceof Grass) {
                    emptyPositions.add(pos);
                }
            }
        }
        if (emptyPositions.isEmpty()) {
            return null;
        }

        return emptyPositions.get(rand.nextInt(emptyPositions.size()));
    }

    public void cleanupSprites() {
        sprites.forEach(sprite -> {
            if (sprite.getGameObject().isDeleted()) {
                cleanUpSprites.add(sprite);
            }
        });
        cleanUpSprites.forEach(Sprite::remove);
        sprites.removeAll(cleanUpSprites);
        cleanUpSprites.clear();
    }

    private void render() {
        sprites.forEach(Sprite::render);
    }

    public void start() {
        gameLoop.start();
    }

    private void resizeScene(int width, int height) {
        rootPane.setPrefSize(width, height + StatusBar.height);
        layer.setPrefSize(width, height);
        Platform.runLater(() -> scene.getWindow().sizeToScene());
    }

    private void useInsecticide() {
        if (gardener.getInsecticideCount() > 0) {
            Position gardenerPosition = gardener.getPosition();

            System.out.println("Position du jardinier : " + gardenerPosition);

            for (Wasp wasp : game.getWasps()) {

                if (wasp.getPosition().equals(gardenerPosition)) {
                    wasps.remove(wasp);

                    gardener.setInsecticideCount(gardener.getInsecticideCount() - 1);
                    game.removeWasp(wasp);

                    return;
                }
            }

        } else {
            System.out.println("oki!");
        }
    }

    private boolean allCarrotsCollected() {
        for (GameObject obj : game.world().getGrid().values()) {
            if (obj instanceof Carots) {
                return false;
            }
        }
        return true;
    }


}