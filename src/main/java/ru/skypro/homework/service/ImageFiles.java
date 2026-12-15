package ru.skypro.homework.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

final class ImageFiles {
    private final Path directory;

    ImageFiles(String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    byte[] read(UUID id) throws IOException {
        return Files.readAllBytes(directory.resolve(id.toString()));
    }

    void write(UUID id, byte[] bytes) throws IOException {
        Files.createDirectories(directory);
        Path temp = Files.createTempFile(directory, "upload-", ".tmp");
        try {
            Files.write(temp, bytes);
            Files.move(temp, directory.resolve(id.toString()));
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    void delete(UUID id) throws IOException {
        Files.deleteIfExists(directory.resolve(id.toString()));
    }
}
