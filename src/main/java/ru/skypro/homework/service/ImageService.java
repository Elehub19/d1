package ru.skypro.homework.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.NoSuchFileException;
import java.util.Arrays;
import java.util.UUID;
import lombok.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@lombok.extern.slf4j.Slf4j
public class ImageService {

    public static final String PATH_PREFIX = "/images/";
    private static final byte[] PNG_HEADER = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10};
    private static final byte[] JPEG_HEADER = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

    private final JdbcTemplate jdbc;

    private final ImageFiles files;

    public ImageService(
            JdbcTemplate jdbc,
            @org.springframework.beans.factory.annotation.Value("${app.images.directory}")
                    String directory) {
        this.jdbc = jdbc;
        this.files = new ImageFiles(directory);
    }

    public StoredImage get(UUID id) {
        try {
            byte[] bytes = files.read(id);
            return new StoredImage(PATH_PREFIX + id, imageType(bytes), bytes);
        } catch (NoSuchFileException ex) {
            return getLegacyImage(id);
        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка чтения изображения", ex);
        }
    }

    private StoredImage getLegacyImage(UUID id) {
        return jdbc
                .query(
                        "SELECT path, media_type, content FROM images WHERE path = ?",
                        (row, index) ->
                                new StoredImage(
                                        row.getString(1),
                                        MediaType.parseMediaType(row.getString(2)),
                                        row.getBytes(3)),
                        PATH_PREFIX + id)
                .stream()
                .findFirst()
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Изображение не найдено"));
    }

    StoredImage save(MultipartFile file) {
        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Не удалось прочитать изображение", ex);
        }
        MediaType type = imageType(content);
        UUID id = UUID.randomUUID();
        try {
            files.write(id, content);
        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка сохранения изображения", ex);
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCompletion(int status) {
                            if (status == STATUS_ROLLED_BACK) {
                                removeFile(id);
                            }
                        }
                    });
        }
        return new StoredImage(PATH_PREFIX + id, type, content);
    }

    StoredImage replace(String previous, MultipartFile file) {
        StoredImage stored = save(file);
        delete(previous);
        return stored;
    }

    void delete(String path) {
        if (path == null || !path.startsWith(PATH_PREFIX)) {
            return;
        }
        UUID id = UUID.fromString(path.substring(PATH_PREFIX.length()));
        jdbc.update("DELETE FROM images WHERE path = ?", path);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            removeFile(id);
                        }
                    });
        } else {
            removeFile(id);
        }
    }

    private void removeFile(UUID id) {
        try {
            files.delete(id);
        } catch (IOException ex) {
            log.warn("Не удалось удалить файл {}", id, ex);
        }
    }

    private static MediaType imageType(byte[] bytes) {
        if (matches(bytes, 0, PNG_HEADER)) {
            return MediaType.IMAGE_PNG;
        }
        if (matches(bytes, 0, JPEG_HEADER)) {
            return MediaType.IMAGE_JPEG;
        }
        if (matches(bytes, 0, marker("GIF87a")) || matches(bytes, 0, marker("GIF89a"))) {
            return MediaType.IMAGE_GIF;
        }
        if (matches(bytes, 0, marker("RIFF")) && matches(bytes, 8, marker("WEBP"))) {
            return MediaType.parseMediaType("image/webp");
        }
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Поддерживаются PNG, JPEG, GIF и WebP");
    }

    private static byte[] marker(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    private static boolean matches(byte[] value, int offset, byte[] marker) {
        return value.length >= offset + marker.length
                && Arrays.equals(value, offset, offset + marker.length, marker, 0, marker.length);
    }

    @Value
    public static class StoredImage {
        String path;
        MediaType mediaType;
        byte[] content;
    }
}
