package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@Schema(name = "Login")
public class Login {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "пароль",
            minLength = 8,
            maxLength = 16)
    @Size(min = 8, max = 16)
    @ToString.Exclude
    private String password;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "логин",
            minLength = 4,
            maxLength = 32)
    @Size(min = 4, max = 32)
    private String username;
}
