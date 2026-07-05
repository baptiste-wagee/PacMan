package fr.univartois.butinfo.ihm.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public class Ghost extends AbstractCharacter {

    private final String originalColor;
    private final BooleanProperty scared = new SimpleBooleanProperty(false);

    public Ghost(PacManGame game, int initialHealth, String color) {
        super(game, initialHealth);
        this.originalColor = color;
    }

    public BooleanProperty scaredProperty() { return scared; }
    public boolean isScared() { return scared.get(); }
    public void setScared(boolean isScared) { this.scared.set(isScared); }
    public String getOriginalColor() { return originalColor; }

    @Override
    public String getName() {
        return originalColor;
    }
}