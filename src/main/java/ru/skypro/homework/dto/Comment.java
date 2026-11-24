package ru.skypro.homework.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Comment")
public class Comment {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "id автора комментария",
            format = "int32")
    private Integer author;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "ссылка на аватар автора комментария")
    private String authorImage;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "имя создателя комментария")
    private String authorFirstName;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "дата и время создания комментария в миллисекундах с 00:00:00 01.01.1970",
            format = "int64")
    private Long createdAt;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "id комментария",
            format = "int32")
    private Integer pk;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "текст комментария")
    private String text;
}
