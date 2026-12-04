package ru.skypro.homework.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ImageService {

    public static final String PATH_PREFIX = "/images/";
    private static final byte[] PNG_HEADER = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10};
    private static final byte[] JPEG_HEADER = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

    private final JdbcTemplate jdbc;

    public StoredImage get(UUID id) {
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
        String path = PATH_PREFIX + UUID.randomUUID();
        jdbc.update(
                "INSERT INTO images (path, media_type, content) VALUES (?, ?, ?)",
                path,
                type.toString(),
                content);
        return new StoredImage(path, type, content);
    }

    StoredImage replace(String previous, MultipartFile file) {
        StoredImage stored = save(file);
        delete(previous);
        return stored;
    }

    void delete(String path) {
        if (path != null && path.startsWith(PATH_PREFIX)) {
            jdbc.update("DELETE FROM images WHERE path = ?", path);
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
