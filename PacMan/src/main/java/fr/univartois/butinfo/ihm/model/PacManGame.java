package fr.univartois.butinfo.ihm.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import fr.univartois.butinfo.ihm.controller.IPacManController;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class PacManGame {

    private IPacManController controller;
    private GameMap map;

    private Player player;
    private List<Ghost> ghosts = new ArrayList<>();
    private Timeline timeline;
    private Timeline playerTimeline;
    private Timeline scareTimeline;

    private Direction currentDirection = Direction.NONE;

    private static final int NB_GHOSTS = 4;
    private final Random random = new Random();

    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final IntegerProperty lives = new SimpleIntegerProperty(3);

    public enum Direction {
        UP, DOWN, LEFT, RIGHT, NONE
    }

    public IntegerProperty scoreProperty() { return score; }
    public IntegerProperty livesProperty() { return lives; }
    public void setController(IPacManController controller) { this.controller = controller; }

    public void initializeGame() {
        this.map = GameMapFactory.createMapWithRandomWalls(15, 20);
        this.controller.prepareMap(this.map);

        for (int row = 0; row < map.getHeight(); row++) {
            for (int col = 0; col < map.getWidth(); col++) {
                Tile tile = map.get(row, col);
                if (tile.getContent() == TileContent.PATH) {
                    if (random.nextDouble() < 0.07) {
                        tile.setGum(Gum.MEGAGUM);
                    } else {
                        tile.setGum(Gum.PACGUM);
                    }
                }
            }
        }

        this.player = new Player(this, 3);
        spawnCharacter(this.player);
        this.controller.bindCharacter(this.player);

        this.ghosts.clear();
        String[] ghostColors = {"red", "pink", "blue", "orange"};
        for (int i = 0; i < NB_GHOSTS; i++) {
            Ghost ghost = new Ghost(this, 1, ghostColors[i % ghostColors.length]);
            spawnCharacter(ghost);
            this.ghosts.add(ghost);
            this.controller.bindCharacter(ghost);
        }

        this.currentDirection = Direction.NONE;

        if (this.scareTimeline != null) {
            this.scareTimeline.stop();
        }

        animateGhosts();
        animatePlayer();
    }

    private void spawnCharacter(AbstractCharacter character) {
        int row, col;
        do {
            row = random.nextInt(map.getHeight());
            col = random.nextInt(map.getWidth());
        } while (map.get(row, col).getContent() == TileContent.WALL);

        character.setPosition(row, col);
    }

    private void triggerMegaGumEffect() {
        if (scareTimeline != null) {
            scareTimeline.stop();
        }

        for (Ghost ghost : ghosts) {
            ghost.setScared(true);
        }

        scareTimeline = new Timeline(new KeyFrame(Duration.seconds(7), e -> {
            for (Ghost ghost : ghosts) {
                ghost.setScared(false);
            }
        }));
        scareTimeline.setCycleCount(1);
        scareTimeline.play();
    }

    private void animateGhosts() {
        if (this.timeline != null) {
            this.timeline.stop();
        }
        this.timeline = new Timeline(new KeyFrame(Duration.millis(400), e -> {
            for (Ghost ghost : ghosts) {
                int dir = random.nextInt(4);
                switch (dir) {
                    case 0 -> moveUp(ghost);
                    case 1 -> moveDown(ghost);
                    case 2 -> moveLeft(ghost);
                    case 3 -> moveRight(ghost);
                }
            }
            checkCollisions();
        }));
        this.timeline.setCycleCount(Animation.INDEFINITE);
        this.timeline.play();
    }

    public void animatePlayer() {
        if (this.playerTimeline != null) {
            this.playerTimeline.stop();
        }
        this.playerTimeline = new Timeline(new KeyFrame(Duration.millis(250), e -> {
            switch (currentDirection) {
                case UP    -> moveUp(this.player);
                case DOWN  -> moveDown(this.player);
                case LEFT  -> moveLeft(this.player);
                case RIGHT -> moveRight(this.player);
                case NONE  -> {}
            }
        }));
        this.playerTimeline.setCycleCount(Animation.INDEFINITE);
        this.playerTimeline.play();
    }

    private void checkAndMove(AbstractCharacter character, int targetRow, int targetCol) {
        if (targetRow >= 0 && targetRow < map.getHeight() && targetCol >= 0 && targetCol < map.getWidth()) {
            Tile targetTile = map.get(targetRow, targetCol);

            if (targetTile.getContent() != TileContent.WALL) {
                character.setPosition(targetRow, targetCol);

                if (character == player) {
                    if (targetTile.getGum() != null) {

                        if (targetTile.getGum() == Gum.MEGAGUM) {
                            score.set(score.get() + 10);
                            triggerMegaGumEffect();
                        } else {
                            score.set(score.get() + 1);
                        }
                        targetTile.setGum(null);
                        if (allGumsEaten()) {
                            this.timeline.stop();
                            this.playerTimeline.stop();
                            if (this.scareTimeline != null) this.scareTimeline.stop();
                            this.controller.showVictory();
                        }
                    }
                    checkCollisions();
                }
            }
        }
    }

    private void checkCollisions() {
        for (Ghost ghost : ghosts) {
            if (player.getRow() == ghost.getRow() && player.getColumn() == ghost.getColumn()) {

                if (ghost.isScared()) {
                    score.set(score.get() + 50);
                    spawnCharacter(ghost);
                } else {

                    lives.set(lives.get() - 1);

                    if (lives.get() <= 0) {
                        this.timeline.stop();
                        this.playerTimeline.stop();
                        if (this.scareTimeline != null) {
                            this.scareTimeline.stop();
                        }
                        System.out.println("GAME OVER !");
                        this.controller.showGameOver();
                    } else {
                        this.currentDirection = Direction.NONE;
                        spawnCharacter(player);
                    }
                }
                break;
            }
        }
    }

    private boolean allGumsEaten() {
        for (int row = 0; row < map.getHeight(); row++) {
            for (int col = 0; col < map.getWidth(); col++) {
                if (map.get(row, col).getGum() != null) return false;
            }
        }
        return true;
    }

    public void moveUp(AbstractCharacter character) { checkAndMove(character, character.getRow() - 1, character.getColumn()); }
    public void moveDown(AbstractCharacter character) { checkAndMove(character, character.getRow() + 1, character.getColumn()); }
    public void moveLeft(AbstractCharacter character) { checkAndMove(character, character.getRow(), character.getColumn() - 1); }
    public void moveRight(AbstractCharacter character) { checkAndMove(character, character.getRow(), character.getColumn() + 1); }

    public void movePlayerUp() {
        this.currentDirection = Direction.UP;
        this.controller.setPlayerRotation(270);
    }

    public void movePlayerDown() {
        this.currentDirection = Direction.DOWN;
        this.controller.setPlayerRotation(90);
    }

    public void movePlayerLeft() {
        this.currentDirection = Direction.LEFT;
        this.controller.setPlayerRotation(180);
    }

    public void movePlayerRight() {
        this.currentDirection = Direction.RIGHT;
        this.controller.setPlayerRotation(0);
    }
}