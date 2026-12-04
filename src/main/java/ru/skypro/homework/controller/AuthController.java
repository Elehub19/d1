package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.util.Optional;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.skypro.homework.dto.Login;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.service.AuthService;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(path = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(operationId = "register", summary = "Регистрация пользователя", tags = "Регистрация")
    @ApiResponse(responseCode = "201", description = "Created", content = @Content)
    @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content)
    public ResponseEntity<Void> register(
            @RequestBody(required = false) @Valid Optional<Register> body) {
        return body.filter(authService::register)
                .map(ignored -> ResponseEntity.status(HttpStatus.CREATED).<Void>build())
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(operationId = "login", summary = "Авторизация пользователя", tags = "Авторизация")
    @ApiResponse(responseCode = "200", description = "OK", content = @Content)
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    public ResponseEntity<Void> login(@RequestBody(required = false) Optional<Login> body) {
        Login login = body.orElseThrow(() -> new BadCredentialsException("Укажите логин и пароль"));
        authService.login(login.getUsername(), login.getPassword());
        return ResponseEntity.ok().build();
    }
}
