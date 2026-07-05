package fr.univartois.butinfo.ihm.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import java.net.URL;
import java.util.NoSuchElementException;
import fr.univartois.butinfo.ihm.model.Player;
import fr.univartois.butinfo.ihm.model.AbstractCharacter;
import fr.univartois.butinfo.ihm.model.GameMap;
import fr.univartois.butinfo.ihm.model.Ghost;
import fr.univartois.butinfo.ihm.model.PacManGame;
import fr.univartois.butinfo.ihm.model.Tile;
import fr.univartois.butinfo.ihm.model.TileContent;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import java.io.IOException;

public class PacManController implements IPacManController {

    private PacManGame game;
    @FXML private GridPane gameGrid;
    @FXML private Pane entityLayer;
    @FXML private Label scoreLabel;
    @FXML private Label lifeLabel;
    @FXML private Button restartButton;
    private ImageView playerView;

    private static final int WIDTH = 25;
    private static final int HEIGHT = 20;
    private static final int TILE_SIZE = 33;

    @FXML
    public void initialize() {
        gameGrid.setAlignment(Pos.CENTER);
        entityLayer.maxWidthProperty().bind(gameGrid.widthProperty());
        entityLayer.maxHeightProperty().bind(gameGrid.heightProperty());
        StackPane.setAlignment(entityLayer, Pos.CENTER);
        remplirGrille();
    }

    @FXML
    private void onRestartClicked() {
        gameGrid.getChildren().clear();
        game.initializeGame();
        game.scoreProperty().set(0);
        game.livesProperty().set(3);
    }

    public void setGame(PacManGame game) {
        this.game = game;
        this.scoreLabel.textProperty().bind(javafx.beans.binding.Bindings.concat("Score : ", game.scoreProperty()));
        this.lifeLabel.textProperty().bind(javafx.beans.binding.Bindings.concat("Vies : ", game.livesProperty()));
    }

    private void remplirGrille() {
        Image wallImg = loadImage("wall.png");
        for (int i = 0; i < WIDTH; i++) {
            for (int j = 0; j < HEIGHT; j++) {
                ImageView wallView = new ImageView(wallImg);
                wallView.setFitWidth(TILE_SIZE);
                wallView.setFitHeight(TILE_SIZE);
                gameGrid.add(wallView, i, j);
            }
        }
    }

    private Image loadImage(String name) {
        try {
            URL url = getClass().getResource("images/" + name);
            if (url == null) {
                url = getClass().getResource("/fr/univartois/butinfo/ihm/view/images/" + name);
            }
            if (url == null) {
                throw new IllegalArgumentException("Fichier non trouvé : " + name);
            }
            return new Image(url.toExternalForm(), TILE_SIZE, TILE_SIZE, true, true);
        } catch (Exception e) {
            throw new NoSuchElementException("Impossible de charger l'image : " + name);
        }
    }

    @Override
    public void prepareMap(GameMap map) {
        gameGrid.getChildren().clear();
        int height = map.getHeight();
        int width = map.getWidth();

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                Tile tile = map.get(row, col);
                ImageView tileView = new ImageView();
                tileView.setFitWidth(TILE_SIZE);
                tileView.setFitHeight(TILE_SIZE);

                tileView.imageProperty().bind(
                    javafx.beans.binding.Bindings.createObjectBinding(
                        () -> {

                            if (tile.getGum() != null) {
                                return loadImage(tile.getGum().getName() + ".png");
                            }

                            if (tile.getContent() == TileContent.PATH) {
                                return null;
                            }

                            return loadImage(tile.getContent().getName().toLowerCase() + ".png");
                        },
                        tile.contentProperty(),
                        tile.gumProperty()
                    )
                );
                gameGrid.add(tileView, col, row);
            }
        }
    }

    @Override
    public void bindCharacter(AbstractCharacter character) {
        ImageView view = new ImageView();
        view.setFitWidth(TILE_SIZE);
        view.setFitHeight(TILE_SIZE);

        if (character instanceof Ghost ghost) {
            view.imageProperty().bind(
                javafx.beans.binding.Bindings.createObjectBinding(
                    () -> {
                        if (ghost.isScared()) {
                            return loadImage("afraid.png");
                        }
                        return loadImage(ghost.getOriginalColor() + ".png");
                    },
                    ghost.scaredProperty()
                )
            );
        } else {

            view.setImage(loadImage(character.getName().toLowerCase() + ".png"));
        }

        GridPane.setConstraints(view, character.getColumn(), character.getRow());
        gameGrid.getChildren().add(view);

        character.rowProperty().addListener((obs, oldV, newV) ->
            GridPane.setConstraints(view, character.getColumn(), newV.intValue())
        );
        character.columnProperty().addListener((obs, oldV, newV) ->
            GridPane.setConstraints(view, newV.intValue(), character.getRow())
        );

        if (character instanceof Player) {
            playerView = view;
        }
    }

    public void setPlayerRotation(double angle) {
    	playerView.setRotate(angle);
    }

    @Override
    public void showGameOver() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fr/univartois/butinfo/ihm/view/PacManGameOver.fxml")
            );
            Scene gameOverScene = new Scene(loader.load());

            PacManGameOverController goController = loader.getController();
            goController.setScore(game.scoreProperty().get());

            Stage stage = (Stage) gameGrid.getScene().getWindow();
            stage.setScene(gameOverScene);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void showVictory() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fr/univartois/butinfo/ihm/view/PacManVictory.fxml")
            );
            Scene victoryScene = new Scene(loader.load());
            PacManGameOverController goController = loader.getController();
            goController.setScore(game.scoreProperty().get());
            Stage stage = (Stage) gameGrid.getScene().getWindow();
            stage.setScene(victoryScene);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}