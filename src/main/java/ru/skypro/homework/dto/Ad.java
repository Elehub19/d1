package ru.skypro.homework.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Ad")
public class Ad {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "id автора объявления",
            format = "int32")
    private Integer author;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "ссылка на картинку объявления")
    private String image;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "id объявления",
            format = "int32")
    private Integer pk;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "цена объявления",
            format = "int32")
    private Integer price;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "заголовок объявления")
    private String title;
}
