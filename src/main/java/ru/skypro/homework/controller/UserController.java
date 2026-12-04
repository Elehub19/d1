package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import ru.skypro.homework.config.WebSecurityConfig;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.service.UserService;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = WebSecurityConfig.BASIC_AUTH_SCHEME)
public class UserController {

    private final UserService users;

    @PostMapping(path = "/users/set_password", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(operationId = "setPassword", summary = "Обновление пароля", tags = "Пользователи")
    @ApiResponse(responseCode = "200", description = "OK", content = @Content)
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content)
    public ResponseEntity<Void> setPassword(
            @RequestBody(required = false) @Valid Optional<NewPassword> body) {
        users.changePassword(
                body.orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST, "Укажите пароли")));
        return ResponseEntity.ok().build();
    }

    @GetMapping(path = "/users/me", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "getUser",
            summary = "Получение информации об авторизованном пользователе",
            tags = "Пользователи")
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = User.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    public ResponseEntity<User> getUser(Principal principal) {
        return ResponseEntity.ok(users.get(principal.getName()));
    }

    @PatchMapping(
            path = "/users/me",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "updateUser",
            summary = "Обновление информации об авторизованном пользователе",
            tags = "Пользователи")
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UpdateUser.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    public ResponseEntity<UpdateUser> updateUser(
            @RequestBody(required = false) @Valid Optional<UpdateUser> body, Principal principal) {
        return ResponseEntity.ok(
                users.update(principal.getName(), body.orElseGet(UpdateUser::new)));
    }

    @PatchMapping(path = "/users/me/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            operationId = "updateUserImage",
            summary = "Обновление аватара авторизованного пользователя",
            tags = "Пользователи")
    @ApiResponse(responseCode = "200", description = "OK", content = @Content)
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    public ResponseEntity<Void> updateUserImage(
            @RequestPart("image") MultipartFile image, Principal principal) {
        users.updateImage(principal.getName(), image);
        return ResponseEntity.ok().build();
    }
}
