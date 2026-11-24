package ru.skypro.homework.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "UpdateUser")
public class UpdateUser {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "имя пользователя",
            minLength = 3,
            maxLength = 10)
    @Size(min = 3, max = 10)
    private String firstName;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "фамилия пользователя",
            minLength = 3,
            maxLength = 10)
    @Size(min = 3, max = 10)
    private String lastName;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "телефон пользователя",
            pattern = "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}")
    @Pattern(regexp = "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}")
    private String phone;
}
