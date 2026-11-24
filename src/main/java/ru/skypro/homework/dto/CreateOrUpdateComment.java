package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(name = "CreateOrUpdateComment")
public class CreateOrUpdateComment {

    @Schema(
            requiredMode = Schema.RequiredMode.REQUIRED,
            description = "текст комментария",
            minLength = 8,
            maxLength = 64)
    @NotNull
    @Size(min = 8, max = 64)
    private String text;
}
