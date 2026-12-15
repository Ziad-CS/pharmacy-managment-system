package com.pharmacy.gui;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public final class Images {

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final Map<String, BufferedImage> THUMBS = new HashMap<>();

    private Images() {
    }

    public static BufferedImage raw(String name) {
        if (CACHE.containsKey(name)) {
            return CACHE.get(name);
        }
        BufferedImage image = null;
        try {
            InputStream stream = Images.class.getResourceAsStream("/assets/images/" + name);
            if (stream != null) {
                image = ImageIO.read(stream);
                stream.close();
            }
        } catch (Exception ignored) {
            image = null;
        }
        if (image == null) {
            File disk = new File("assets/images/" + name);
            if (disk.isFile()) {
                try {
                    image = ImageIO.read(disk);
                } catch (Exception ignored) {
                    image = null;
                }
            }
        }
        CACHE.put(name, image);
        return image;
    }

    public static BufferedImage thumb(String name, int size, int radius) {
        String key = name + size + radius;
        BufferedImage cached = THUMBS.get(key);
        if (cached != null) {
            return cached;
        }
        BufferedImage source = raw(name);
        if (source == null) {
            return null;
        }
        BufferedImage image = Theme.rounded(source, size, size, radius);
        THUMBS.put(key, image);
        return image;
    }

    public static String forCategory(String category) {
        if (category == null) {
            return "tablets.jpg";
        }
        switch (category) {
            case "Antibiotic":
                return "capsules.jpg";
            case "Antihistamine":
                return "capsules-2.jpg";
            case "Cardiovascular":
                return "tablets-2.jpg";
            case "Dermatology":
                return "cream.jpg";
            case "Diabetes":
                return "tablets-2.jpg";
            case "Gastrointestinal":
                return "syrup.jpg";
            case "Respiratory":
                return "inhaler.jpg";
            case "Vitamin":
                return "vitamins.jpg";
            case "Other":
                return "drops.jpg";
            default:
                return "tablets.jpg";
        }
    }
}
