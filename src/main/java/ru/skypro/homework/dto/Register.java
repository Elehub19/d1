package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@Schema(name = "Register")
public class Register {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "логин",
            minLength = 4,
            maxLength = 32)
    @Size(min = 4, max = 32)
    private String username;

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
            description = "имя пользователя",
            minLength = 2,
            maxLength = 16)
    @Size(min = 2, max = 16)
    private String firstName;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "фамилия пользователя",
            minLength = 2,
            maxLength = 16)
    @Size(min = 2, max = 16)
    private String lastName;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "телефон пользователя",
            pattern = "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}")
    @Pattern(regexp = "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}")
    private String phone;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "роль пользователя",
            type = "string",
            allowableValues = {"USER", "ADMIN"})
    private Role role;
}
