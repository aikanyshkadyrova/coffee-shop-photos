package com.example.demo.service;

import com.example.demo.exception.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Saves uploaded photos of menu items into the "uploads" folder of the project.
 * The photo is then available in the browser as /uploads/<file name> (see WebConfig).
 */
@Service
public class PhotoService {

    public static final String UPLOAD_DIR = "uploads";

    public String save(MultipartFile photo) {
        // Validation: only pictures are allowed
        String type = photo.getContentType();
        if (type == null || !type.startsWith("image/")) {
            throw new ValidationException("Photo must be an image (jpg, png, webp).");
        }
        // a random unique name, so two photos never have the same name
        String fileName = UUID.randomUUID() + extension(photo.getOriginalFilename());
        try {
            Path folder = Paths.get(UPLOAD_DIR);
            Files.createDirectories(folder);
            photo.transferTo(folder.resolve(fileName).toAbsolutePath());
        } catch (IOException e) {
            throw new ValidationException("Could not save the photo.");
        }
        return "/uploads/" + fileName;
    }

    // "latte.JPG" -> ".jpg"
    private String extension(String originalName) {
        if (originalName == null || !originalName.contains(".")) {
            return ".jpg";
        }
        return originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
    }
}
