package com.foundit.ui;

import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service for handling image uploads with drag-and-drop, thumbnails, validation, and compression
 */
public class ImageUploadService {
    
    private static final int MAX_IMAGE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final int THUMBNAIL_SIZE = 100;
    private static final int MAX_IMAGE_DIMENSION = 1024;
    private static final String IMAGE_FOLDER = "images";
    
    private List<File> selectedImages;
    private FlowPane thumbnailContainer;
    private Label dropZoneLabel;
    
    public ImageUploadService() {
        this.selectedImages = new ArrayList<>();
        createImageFolder();
    }
    
    /**
     * Create the images folder if it doesn't exist
     */
    private void createImageFolder() {
        try {
            Path imageFolderPath = Paths.get(IMAGE_FOLDER);
            if (!Files.exists(imageFolderPath)) {
                Files.createDirectories(imageFolderPath);
            }
        } catch (IOException e) {
            System.err.println("Could not create images folder: " + e.getMessage());
        }
    }
    
    /**
     * Open file chooser for image selection
     * @param stage The stage to open the file chooser on
     */
    public void openFileChooser(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Images");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        List<File> selectedFiles = fileChooser.showOpenMultipleDialog(stage);
        if (selectedFiles != null && !selectedFiles.isEmpty()) {
            addImages(selectedFiles);
        }
    }
    
    /**
     * Add images to the upload service
     * @param images List of image files to add
     */
    public void addImages(List<File> images) {
        for (File image : images) {
            if (validateImage(image)) {
                selectedImages.add(image);
            }
        }
        updateThumbnails();
    }
    
    /**
     * Validate image file
     * @param imageFile The image file to validate
     * @return true if valid, false otherwise
     */
    public boolean validateImage(File imageFile) {
        // Check file size
        if (imageFile.length() > MAX_IMAGE_SIZE) {
            System.err.println("Image file too large: " + imageFile.getName());
            return false;
        }
        
        // Check if it's actually an image
        try {
            BufferedImage img = ImageIO.read(imageFile);
            if (img == null) {
                System.err.println("Invalid image file: " + imageFile.getName());
                return false;
            }
        } catch (IOException e) {
            System.err.println("Error reading image file: " + imageFile.getName() + " - " + e.getMessage());
            return false;
        }
        
        return true;
    }
    
    /**
     * Compress and resize image to maximum dimension
     * @param originalImage The original image file
     * @return Path to the compressed image file
     */
    public String compressAndResizeImage(File originalImage) {
        try {
            // Read the original image
            BufferedImage originalBufferedImage = ImageIO.read(originalImage);
            
            // Calculate new dimensions
            int originalWidth = originalBufferedImage.getWidth();
            int originalHeight = originalBufferedImage.getHeight();
            
            if (originalWidth <= MAX_IMAGE_DIMENSION && originalHeight <= MAX_IMAGE_DIMENSION) {
                // Image is already small enough, just copy it
                return copyImageToImagesFolder(originalImage);
            }
            
            // Calculate scaling factor
            double scale = Math.min((double) MAX_IMAGE_DIMENSION / originalWidth, 
                                   (double) MAX_IMAGE_DIMENSION / originalHeight);
            
            int newWidth = (int) (originalWidth * scale);
            int newHeight = (int) (originalHeight * scale);
            
            // Resize the image
            BufferedImage resizedImage = resizeImage(originalBufferedImage, newWidth, newHeight);
            
            // Generate unique filename
            String fileName = UUID.randomUUID().toString() + getFileExtension(originalImage);
            Path outputPath = Paths.get(IMAGE_FOLDER, fileName);
            
            // Save the compressed image
            String format = getImageFormat(originalImage);
            ImageIO.write(resizedImage, format, outputPath.toFile());
            
            return outputPath.toString();
        } catch (IOException e) {
            System.err.println("Error compressing image: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Copy image to images folder without compression
     * @param originalImage The original image file
     * @return Path to the copied image file
     */
    private String copyImageToImagesFolder(File originalImage) {
        try {
            String fileName = UUID.randomUUID().toString() + getFileExtension(originalImage);
            Path sourcePath = originalImage.toPath();
            Path targetPath = Paths.get(IMAGE_FOLDER, fileName);
            
            Files.copy(sourcePath, targetPath);
            return targetPath.toString();
        } catch (IOException e) {
            System.err.println("Error copying image: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Resize image to specified dimensions
     * @param originalImage The original image
     * @param targetWidth The target width
     * @param targetHeight The target height
     * @return Resized image
     */
    private BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
        BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics2D = resizedImage.createGraphics();
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics2D.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
        graphics2D.dispose();
        return resizedImage;
    }
    
    /**
     * Get file extension
     * @param file The file
     * @return File extension
     */
    private String getFileExtension(File file) {
        String name = file.getName();
        int lastDotIndex = name.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return name.substring(lastDotIndex);
        }
        return "";
    }
    
    /**
     * Get image format for ImageIO
     * @param file The image file
     * @return Image format string
     */
    private String getImageFormat(File file) {
        String extension = getFileExtension(file).toLowerCase();
        switch (extension) {
            case ".jpg":
            case ".jpeg":
                return "jpg";
            case ".png":
                return "png";
            case ".gif":
                return "gif";
            default:
                return "jpg";
        }
    }
    
    /**
     * Update thumbnail display
     */
    private void updateThumbnails() {
        if (thumbnailContainer != null) {
            thumbnailContainer.getChildren().clear();
            
            for (File imageFile : selectedImages) {
                try {
                    // Create thumbnail
                    Image originalImage = new Image(imageFile.toURI().toString());
                    ImageView thumbnailView = new ImageView(originalImage);
                    
                    // Scale to thumbnail size while maintaining aspect ratio
                    thumbnailView.setPreserveRatio(true);
                    thumbnailView.setFitWidth(THUMBNAIL_SIZE);
                    thumbnailView.setFitHeight(THUMBNAIL_SIZE);
                    
                    // Add to container
                    thumbnailContainer.getChildren().add(thumbnailView);
                } catch (Exception e) {
                    System.err.println("Error creating thumbnail for: " + imageFile.getName());
                }
            }
        }
    }
    
    /**
     * Get selected images
     * @return List of selected image files
     */
    public List<File> getSelectedImages() {
        return new ArrayList<>(selectedImages);
    }
    
    /**
     * Clear selected images
     */
    public void clearImages() {
        selectedImages.clear();
        updateThumbnails();
    }
    
    /**
     * Set thumbnail container for displaying thumbnails
     * @param container The FlowPane container for thumbnails
     */
    public void setThumbnailContainer(FlowPane container) {
        this.thumbnailContainer = container;
    }
    
    /**
     * Set drop zone label for drag-and-drop feedback
     * @param label The label to update with drag-and-drop feedback
     */
    public void setDropZoneLabel(Label label) {
        this.dropZoneLabel = label;
    }
    
    /**
     * Compress all selected images
     * @return List of paths to compressed images
     */
    public List<String> compressAllImages() {
        List<String> compressedImagePaths = new ArrayList<>();
        for (File imageFile : selectedImages) {
            String compressedPath = compressAndResizeImage(imageFile);
            if (compressedPath != null) {
                compressedImagePaths.add(compressedPath);
            }
        }
        return compressedImagePaths;
    }
}