package fr.univartois.butinfo.ihm.model;

public enum TileContent {

    PATH,

    WALL;

    public String getName() {
        return name().toLowerCase();
    }

    public boolean isEmpty() {
        return this == PATH;
    }

}
