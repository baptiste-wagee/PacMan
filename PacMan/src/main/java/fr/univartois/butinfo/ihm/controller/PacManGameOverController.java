package fr.univartois.butinfo.ihm.controller;

import fr.univartois.butinfo.ihm.PacManApplication;
import fr.univartois.butinfo.ihm.model.PacManGame;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import java.io.IOException;

public class PacManGameOverController {

    @FXML private Label scoreLabel;

    public void setScore(int score) {
        scoreLabel.setText("Score total : " + score);
    }

    @FXML
    private void onRestartClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fr/univartois/butinfo/ihm/view/PacMan.fxml")
            );
            Scene scene = new Scene(loader.load());

            PacManController controller = loader.getController();
            PacManGame game = new PacManGame();
            game.setController(controller);
            controller.setGame(game);
            scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                switch (event.getCode()) {
                    case UP, Z    -> game.movePlayerUp();
                    case DOWN, S  -> game.movePlayerDown();
                    case LEFT, Q  -> game.movePlayerLeft();
                    case RIGHT, D -> game.movePlayerRight();
                    default       -> {}
                }
            });

            Stage stage = (Stage) scoreLabel.getScene().getWindow();
            stage.setScene(scene);
            game.initializeGame();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}