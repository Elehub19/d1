package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@Schema(name = "NewPassword")
public class NewPassword {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "текущий пароль",
            minLength = 8,
            maxLength = 16)
    @Size(min = 8, max = 16)
    @ToString.Exclude
    private String currentPassword;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "новый пароль",
            minLength = 8,
            maxLength = 16)
    @Size(min = 8, max = 16)
    @ToString.Exclude
    private String newPassword;
}
