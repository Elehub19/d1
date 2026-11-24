package ru.skypro.homework.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "User")
public class User {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "id пользователя",
            format = "int32")
    private Integer id;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "логин пользователя")
    private String email;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "имя пользователя")
    private String firstName;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "фамилия пользователя")
    private String lastName;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "телефон пользователя")
    private String phone;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "роль пользователя",
            type = "string",
            allowableValues = {"USER", "ADMIN"})
    private Role role;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "ссылка на аватар пользователя")
    private String image;
}
