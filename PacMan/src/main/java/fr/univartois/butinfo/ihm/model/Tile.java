package fr.univartois.butinfo.ihm.model;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class Tile {

    private final int row;
    private final int column;
    private final ObjectProperty<TileContent> content = new SimpleObjectProperty<>();

    private final ObjectProperty<Gum> gum = new SimpleObjectProperty<>(null);

    public Tile(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public TileContent getContent() {
        return content.get();
    }

    public void setContent(TileContent content) {
        this.content.set(content);
    }

    public ObjectProperty<TileContent> contentProperty() {
        return content;
    }

    public Gum getGum() {
        return gum.get();
    }

    public void setGum(Gum gum) {
        this.gum.set(gum);
    }

    public ObjectProperty<Gum> gumProperty() {
        return gum;
    }

    public boolean isEmpty() {
        return content.get() != null && content.get().isEmpty();
    }
}