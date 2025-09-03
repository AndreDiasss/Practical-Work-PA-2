package pt.isec.pa.chess.ui.gui;

import java.util.HashMap;
import java.io.InputStream;
import java.util.Map;
import javafx.scene.image.Image;

public class ImageManager {
    private static final Map<String, Image> images = new HashMap<>();

    private ImageManager() {}

    public static Image getImage(String filename) {
        Image image = images.get(filename);
        if(image != null) {
            return image;
        }

        String fullPath = "/images/pieces/" + filename;

        try(InputStream is = ImageManager.class.getResourceAsStream(fullPath)){
            if(is == null)
                throw new IllegalArgumentException("Image not found: " + fullPath);

                image = new Image(is);
                images.put(filename, image);
                return image;

        }catch (Exception e) {
            System.out.println("Error loading image: " + filename);
            return null;
        }
    }

    public static void clearCache() {
        images.clear();
    }
}
