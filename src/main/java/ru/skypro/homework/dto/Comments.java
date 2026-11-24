package ru.skypro.homework.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Comments")
public class Comments {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "общее количество комментариев",
            format = "int32")
    private Integer count = 0;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<Comment> results = List.of();
}
