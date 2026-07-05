package fr.univartois.butinfo.ihm.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public abstract class AbstractCharacter {

    private final IntegerProperty row;

    private final IntegerProperty column;

    private int health;

    protected PacManGame game;

    protected AbstractCharacter(PacManGame game, int initialHealth) {
        this.game = game;
        this.health = initialHealth;
        this.row = new SimpleIntegerProperty();
        this.column = new SimpleIntegerProperty();
    }

    public abstract String getName();

    public int getRow() {
        return row.get();
    }

    public IntegerProperty rowProperty() {
        return row;
    }

    public int getColumn() {
        return column.get();
    }

    public IntegerProperty columnProperty() {
        return column;
    }

    public void setPosition(int row, int column) {
        this.row.set(row);
        this.column.set(column);
    }

    public int getHealth() {
        return health;
    }

    public void incHealth() {
        health++;
    }

    public void decHealth() {
        health--;
    }
}