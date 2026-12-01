package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Hidden;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.skypro.homework.service.ImageService;

@RestController
@RequiredArgsConstructor
@Hidden
public class ImageController {

    private final ImageService images;

    @GetMapping(ImageService.PATH_PREFIX + "{id}")
    public ResponseEntity<byte[]> get(@PathVariable("id") UUID id) {
        ImageService.StoredImage image = images.get(id);
        return ResponseEntity.ok().contentType(image.getMediaType()).body(image.getContent());
    }
}
