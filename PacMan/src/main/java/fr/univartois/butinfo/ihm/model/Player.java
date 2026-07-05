package fr.univartois.butinfo.ihm.model;

public class Player extends AbstractCharacter {

	public Player(PacManGame game, int initialHealth) {
	    super(game, initialHealth);
	}

	@Override
	public String getName() {
		return "pacman";
	}

}
