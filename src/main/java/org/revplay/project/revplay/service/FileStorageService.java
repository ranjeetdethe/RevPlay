package org.revplay.project.revplay.service;

import org.revplay.project.revplay.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * File Storage Service
 * Handles file uploads for audio and images
 */
@Service
public class FileStorageService {

    private final Path audioStorageLocation;
    private final Path imageStorageLocation;

    public FileStorageService(@Value("${file.audio-dir}") String audioDir,
            @Value("${file.image-dir}") String imageDir) {
        this.audioStorageLocation = Paths.get(audioDir).toAbsolutePath().normalize();
        this.imageStorageLocation = Paths.get(imageDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.audioStorageLocation);
            Files.createDirectories(this.imageStorageLocation);
        } catch (Exception ex) {
            throw new FileStorageException("Could not create upload directories", ex);
        }
    }

    /**
     * Store audio file
     */
    public String storeAudioFile(MultipartFile file, Long userId) {
        return storeFile(file, audioStorageLocation, userId, "audio");
    }

    /**
     * Store image file
     */
    public String storeImageFile(MultipartFile file, Long userId) {
        return storeFile(file, imageStorageLocation, userId, "image");
    }

    /**
     * Generic file storage method
     */
    private String storeFile(MultipartFile file, Path location, Long userId, String type) {
        // Validate file
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());

        if (originalFilename.contains("..")) {
            throw new FileStorageException("Invalid file path: " + originalFilename);
        }

        // Generate unique filename
        String fileExtension = getFileExtension(originalFilename);
        String filename = userId + "_" + UUID.randomUUID().toString() + fileExtension;

        try {
            // Create user directory if not exists
            Path userDir = location.resolve(userId.toString());
            Files.createDirectories(userDir);

            // Copy file to target location
            Path targetLocation = userDir.resolve(filename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Return relative path for URL
            return type + "/" + userId + "/" + filename;
        } catch (IOException ex) {
            throw new FileStorageException("Could not store file " + filename, ex);
        }
    }

    /**
     * Get file extension
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        return (lastDotIndex == -1) ? "" : filename.substring(lastDotIndex);
    }

    /**
     * Validate audio file
     */
    public void validateAudioFile(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("audio/")) {
            throw new FileStorageException("Only audio files are allowed");
        }

        // Check file size (50MB max)
        if (file.getSize() > 50 * 1024 * 1024) {
            throw new FileStorageException("File size exceeds maximum limit of 50MB");
        }
    }

    /**
     * Validate image file
     */
    public void validateImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new FileStorageException("Only image files are allowed");
        }

        // Check file size (5MB max for images)
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new FileStorageException("Image size exceeds maximum limit of 5MB");
        }
    }

    /**
     * Load file as resource
     */
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath;
            if (fileName.startsWith("audio/")) {
                filePath = this.audioStorageLocation.resolve(fileName.substring(6)).normalize();
            } else if (fileName.startsWith("image/")) {
                filePath = this.imageStorageLocation.resolve(fileName.substring(6)).normalize();
            } else {
                // Try finding in both or assume relative to root if needed?
                // For now, assume it might be a direct path if not prefixed, but our storage
                // always prefixes.
                // Fallback to audio location
                filePath = this.audioStorageLocation.resolve(fileName).normalize();
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return resource;
            } else {
                throw new FileStorageException("File not found " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new FileStorageException("File not found " + fileName, ex);
        }
    }
}
