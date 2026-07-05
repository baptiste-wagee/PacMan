package fr.univartois.butinfo.ihm.controller;

import fr.univartois.butinfo.ihm.model.AbstractCharacter;
import fr.univartois.butinfo.ihm.model.GameMap;

public interface IPacManController {

	void setPlayerRotation(double angle);

	void prepareMap(GameMap map);

	void bindCharacter(AbstractCharacter character);

	void showGameOver();

	void showVictory();
}