package com.example.starter.todo.services;



import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Base64;

public class ImageUtils {
    public static String BASE_64_JPEG = "jpeg";
    public static String BASE_64_PNG = "png";
    public static String BASE_64_GIF = "gif";


    public static String convertToBase64(String imageFileName) {
        String imageFormat = detectFormat(imageFileName);

        try (InputStream is = ImageUtils.class.getResourceAsStream("/templates/images/" + imageFileName)) {
            if (is == null) {
                throw new IllegalArgumentException("Image not found in resources/templates/: " + imageFileName);
            }
            byte[] imageBytes = is.readAllBytes();
            return converter(imageBytes, imageFormat);
        } catch (IOException e) {
            throw new RuntimeException("Failed to convert image: " + imageFileName, e);
        }
    }

    /**
     * Converts image file to Base64 given path + format explicitly
     */
    public static String convertImageToBase64(String imageFileName, String imageFormat) {
        try (InputStream is = ImageUtils.class.getResourceAsStream("/templates/" + imageFileName)) {
            if (is == null) {
                throw new IllegalArgumentException("Image not found in resources/templates/: " + imageFileName);
            }
            byte[] imageBytes = is.readAllBytes();
            return converter(imageBytes, imageFormat);
        } catch (IOException e) {
            throw new RuntimeException("Failed to convert image: " + imageFileName, e);
        }
    }

    /**
     * Helper: Encode bytes to Base64 and build data URI
     */
    public static String converter(byte[] imageBytes, String imageFormat) {
        String base64 = Base64.getEncoder().encodeToString(imageBytes);
        return "data:image/" + imageFormat + ";base64," + base64;
    }

    /**
     * Utility: Load file bytes
     */
    private static byte[] loadFileAsBytes(String path) throws IOException {
        File file = new File(path);
        try (FileInputStream fis = new FileInputStream(file)) {
            return fis.readAllBytes();
        }
    }

    private static String detectFormat(String imageFileName) {
        String lower = imageFileName.toLowerCase();
        if (lower.endsWith(".png")) return BASE_64_PNG;
        if (lower.endsWith(".gif")) return BASE_64_GIF;
        return BASE_64_JPEG; // default
    }
}
