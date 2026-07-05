package fr.univartois.butinfo.ihm;

import javafx.application.Application;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import java.io.IOException;
import fr.univartois.butinfo.ihm.model.PacManGame;
import fr.univartois.butinfo.ihm.controller.PacManController;

public class PacManApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
    	FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("view/PacMan.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Pac-Man");
        stage.setScene(scene);
        stage.show();

        PacManController controller = fxmlLoader.getController();
        PacManGame game = new PacManGame();

        game.setController(controller);
        controller.setGame(game);

        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            switch (event.getCode()) {
                case UP:
                case Z:
                    game.movePlayerUp();
                    break;
                case DOWN:
                case S:
                    game.movePlayerDown();
                    break;
                case LEFT:
                case Q:
                    game.movePlayerLeft();
                    break;
                case RIGHT:
                case D:
                    game.movePlayerRight();
                    break;
                default:
                    break;
            }
        });

        game.initializeGame();
    }

    public static void main(String[] args) {
        launch();
    }
}