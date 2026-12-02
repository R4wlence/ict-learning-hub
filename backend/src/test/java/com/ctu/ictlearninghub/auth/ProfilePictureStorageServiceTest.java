package com.ctu.ictlearninghub.auth;

import com.ctu.ictlearninghub.auth.service.authservice.ProfilePictureStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfilePictureStorageServiceTest {
    @TempDir
    Path uploadDirectory;

    @Test
    void storesValidJpegAndReturnsItsPublicUrl() throws IOException {
        byte[] jpeg = createJpeg();
        ProfilePictureStorageService storageService =
                new ProfilePictureStorageService(uploadDirectory.toString(), "http://localhost:8080");
        MockMultipartFile file = new MockMultipartFile("file", "avatar.JPG", "image/jpeg", jpeg);

        String pictureUrl = storageService.store(file, 42L);
        Path storedFile = uploadDirectory.resolve(pictureUrl.substring(pictureUrl.lastIndexOf('/') + 1));

        assertTrue(pictureUrl.startsWith("http://localhost:8080/uploads/profile-pictures/"));
        assertArrayEquals(jpeg, Files.readAllBytes(storedFile));
    }

    @Test
    void onlyDeletesThePreviousPictureOwnedByTheUser() throws IOException {
        ProfilePictureStorageService storageService =
                new ProfilePictureStorageService(uploadDirectory.toString(), "http://localhost:8080");
        MockMultipartFile file = new MockMultipartFile("file", "avatar.jpg", "image/jpeg", createJpeg());
        String pictureUrl = storageService.store(file, 42L);

        storageService.deletePreviousPicture(pictureUrl, "http://localhost:8080/new-picture.jpg", 43L);
        assertTrue(Files.exists(uploadDirectory.resolve(pictureUrl.substring(pictureUrl.lastIndexOf('/') + 1))));

        storageService.deletePreviousPicture(pictureUrl, "http://localhost:8080/new-picture.jpg", 42L);
        assertTrue(Files.notExists(uploadDirectory.resolve(pictureUrl.substring(pictureUrl.lastIndexOf('/') + 1))));
    }

    @Test
    void rejectsNonJpegFilesAndFilesWithInvalidJpegContent() throws IOException {
        ProfilePictureStorageService storageService =
                new ProfilePictureStorageService(uploadDirectory.toString(), "http://localhost:8080");

        MockMultipartFile pngNamedFile = new MockMultipartFile("file", "avatar.png", "image/png", createJpeg());
        MockMultipartFile invalidJpeg = new MockMultipartFile("file", "avatar.jpg", "image/jpeg",
                "not a JPEG".getBytes());

        assertThrows(ResponseStatusException.class, () -> storageService.store(pngNamedFile, 42L));
        assertThrows(ResponseStatusException.class, () -> storageService.store(invalidJpeg, 42L));
    }

    private byte[] createJpeg() throws IOException {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", output);
        return output.toByteArray();
    }
}
