package fr.univartois.butinfo.ihm.model;

import java.util.Random;

public class GameMapFactory {

    private static final Random RANDOM = new Random();

    private GameMapFactory() {
        throw new AssertionError("No GameMapFactory instances for you!");
    }

    public static GameMap createEmptyMap(int height, int width) {
        GameMap map = new GameMap(height, width);

        for (int i = 0; i < width; i++) {
            map.get(0, i).setContent(TileContent.WALL);
            map.get(height - 1, i).setContent(TileContent.WALL);
        }

        for (int i = 0; i < height; i++) {
            map.get(i, 0).setContent(TileContent.WALL);
            map.get(i, width - 1).setContent(TileContent.WALL);
        }

        for (int i = 1; i < (height - 1); i++) {
            for (int j = 1; j < (width - 1); j++) {
                map.get(i, j).setContent(TileContent.PATH);
            }
        }

        return map;
    }

    public static GameMap createMapWithRegularIntermediateWall(int height, int width) {
        GameMap map = createEmptyMap(height, width);

        for (int i = 2; i < (height - 1); i += 2) {
            for (int j = 2; j < (width - 2); j++) {
                map.get(i, j).setContent(TileContent.WALL);
            }
        }

        return map;
    }

    public static GameMap createMapWithRandomWalls(int height, int width) {
        GameMap map = createMapWithRegularIntermediateWall(height, width);

        for (int i = 3; i < height - 2; i += 2) {
        	map.get(i, RANDOM.nextInt(1, width - 1)).setContent(TileContent.WALL);
        }

        return map;
    }

}
