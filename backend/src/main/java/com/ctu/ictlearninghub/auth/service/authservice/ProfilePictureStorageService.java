package com.ctu.ictlearninghub.auth.service.authservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.UUID;

@Service
public class ProfilePictureStorageService {
    private static final Logger logger = LoggerFactory.getLogger(ProfilePictureStorageService.class);
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final long MAX_PIXEL_COUNT = 16_000_000;
    private static final String PUBLIC_PATH = "/uploads/profile-pictures/";

    private final Path uploadDirectory;
    private final String backendUrl;

    public ProfilePictureStorageService(
            @Value("${app.upload.profile-picture-dir:uploads/profile-pictures}") String uploadDirectory,
            @Value("${app.backend.url:http://localhost:8080}") String backendUrl) {
        this.uploadDirectory = Paths.get(uploadDirectory).toAbsolutePath().normalize();
        this.backendUrl = backendUrl.replaceAll("/+$", "");
        try {
            Files.createDirectories(this.uploadDirectory);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create profile picture upload directory", exception);
        }
    }

    public Path getUploadDirectory() {
        return uploadDirectory;
    }

    public String store(MultipartFile file, long userId) {
        if (file == null || file.isEmpty() || file.getSize() > MAX_FILE_SIZE) {
            throw invalidPicture();
        }

        String originalFilename = file.getOriginalFilename();
        int extensionIndex = originalFilename == null ? -1 : originalFilename.lastIndexOf('.');
        String extension = extensionIndex < 0 ? "" : originalFilename.substring(extensionIndex + 1);
        if (!extension.equalsIgnoreCase("jpg") && !extension.equalsIgnoreCase("jpeg")) {
            throw invalidPicture();
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.equalsIgnoreCase("image/jpeg")
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw invalidPicture();
        }

        byte[] contents;
        try {
            contents = file.getBytes();
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not read uploaded profile picture", exception);
        }
        if (contents.length > MAX_FILE_SIZE) {
            throw invalidPicture();
        }
        validateJpeg(contents);

        String filename = userId + "-" + UUID.randomUUID() + ".jpg";
        try {
            Files.write(uploadDirectory.resolve(filename), contents);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not save uploaded profile picture", exception);
        }
        return backendUrl + PUBLIC_PATH + filename;
    }

    public void deletePreviousPicture(String previousUrl, String currentUrl, long userId) {
        if (previousUrl == null || previousUrl.equals(currentUrl)) {
            return;
        }

        try {
            if (!previousUrl.startsWith(backendUrl + PUBLIC_PATH)) {
                return;
            }
            String previousPath = URI.create(previousUrl).getPath();
            Path previousFile = Paths.get(previousPath).getFileName();
            if (previousFile == null) {
                return;
            }
            String filename = previousFile.toString();
            if (!filename.matches(userId + "-[0-9a-fA-F-]{36}\\.jpg")
                    || !previousPath.startsWith(PUBLIC_PATH)) {
                return;
            }
            Files.deleteIfExists(uploadDirectory.resolve(filename).normalize());
        } catch (IllegalArgumentException | IOException exception) {
            logger.warn("Could not remove previous profile picture", exception);
        }
    }

    private void validateJpeg(byte[] contents) {
        if (contents.length < 3 || (contents[0] & 0xFF) != 0xFF
                || (contents[1] & 0xFF) != 0xD8 || (contents[2] & 0xFF) != 0xFF) {
            throw invalidPicture();
        }

        try (ImageInputStream imageInput = ImageIO.createImageInputStream(new ByteArrayInputStream(contents))) {
            if (imageInput == null) {
                throw invalidPicture();
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw invalidPicture();
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || (long) width * height > MAX_PIXEL_COUNT
                        || reader.read(0) == null) {
                    throw invalidPicture();
                }
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw invalidPicture();
        }
    }

    private ResponseStatusException invalidPicture() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Upload a valid JPEG or JPG image no larger than 5 MB");
    }
}
