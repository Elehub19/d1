package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.security.Principal;
import java.util.Optional;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.config.WebSecurityConfig;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.service.AdService;

@RestController
@RequiredArgsConstructor
public class AdController {

    private final AdService ads;

    @GetMapping(path = "/ads", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "getAllAds",
            summary = "Получение всех объявлений",
            tags = "Объявления")
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Ads.class)))
    public ResponseEntity<Ads> getAllAds() {
        return ResponseEntity.ok(ads.getAll());
    }

    @PostMapping(
            path = "/ads",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "addAd",
            summary = "Добавление объявления",
            tags = "Объявления",
            security = @SecurityRequirement(name = WebSecurityConfig.BASIC_AUTH_SCHEME))
    @ApiResponse(
            responseCode = "201",
            description = "Created",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Ad.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    public ResponseEntity<Ad> addAd(
            @RequestPart("properties") @Valid CreateOrUpdateAd properties,
            @RequestPart("image") MultipartFile image,
            Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ads.create(principal.getName(), properties, image));
    }

    @GetMapping(path = "/ads/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "getAds",
            summary = "Получение информации об объявлении",
            tags = "Объявления",
            security = @SecurityRequirement(name = WebSecurityConfig.BASIC_AUTH_SCHEME))
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ExtendedAd.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    @ApiResponse(responseCode = "404", description = "Not found", content = @Content)
    public ResponseEntity<ExtendedAd> getAds(@PathVariable("id") int id) {
        return ResponseEntity.ok(ads.get(id));
    }

    @DeleteMapping("/ads/{id}")
    @Operation(
            operationId = "removeAd",
            summary = "Удаление объявления",
            tags = "Объявления",
            security = @SecurityRequirement(name = WebSecurityConfig.BASIC_AUTH_SCHEME))
    @ApiResponse(responseCode = "204", description = "No Content", content = @Content)
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    @ApiResponse(responseCode = "404", description = "Not found", content = @Content)
    public ResponseEntity<Void> removeAd(@PathVariable("id") int id, Principal principal) {
        ads.delete(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(
            path = "/ads/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "updateAds",
            summary = "Обновление информации об объявлении",
            tags = "Объявления",
            security = @SecurityRequirement(name = WebSecurityConfig.BASIC_AUTH_SCHEME))
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Ad.class)))
    @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    @ApiResponse(responseCode = "404", description = "Not found", content = @Content)
    public ResponseEntity<Ad> updateAds(
            @PathVariable("id") int id,
            @RequestBody(required = false) @Valid Optional<CreateOrUpdateAd> body,
            Principal principal) {
        return ResponseEntity.ok(
                ads.update(id, principal.getName(), body.orElseGet(CreateOrUpdateAd::new)));
    }

    @GetMapping(path = "/ads/me", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "getAdsMe",
            summary = "Получение объявлений авторизованного пользователя",
            tags = "Объявления",
            security = @SecurityRequirement(name = WebSecurityConfig.BASIC_AUTH_SCHEME))
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Ads.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    public ResponseEntity<Ads> getAdsMe(Principal principal) {
        return ResponseEntity.ok(ads.getMine(principal.getName()));
    }

    @PatchMapping(
            path = "/ads/{id}/image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    @Operation(
            operationId = "updateImage",
            summary = "Обновление картинки объявления",
            tags = "Объявления",
            security = @SecurityRequirement(name = WebSecurityConfig.BASIC_AUTH_SCHEME))
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            array =
                                    @ArraySchema(
                                            schema = @Schema(type = "string", format = "byte"))))
    @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    @ApiResponse(responseCode = "404", description = "Not found", content = @Content)
    public ResponseEntity<byte[]> updateImage(
            @PathVariable("id") int id,
            @RequestPart("image") MultipartFile image,
            Principal principal) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(ads.updateImage(id, principal.getName(), image));
    }
}
