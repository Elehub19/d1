package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(name = "CreateOrUpdateAd")
public class CreateOrUpdateAd {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "заголовок объявления",
            minLength = 4,
            maxLength = 32)
    @Size(min = 4, max = 32)
    private String title;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "цена объявления",
            format = "int32",
            minimum = "0",
            maximum = "10000000")
    @Min(0)
    @Max(10000000)
    private Integer price;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "описание объявления",
            minLength = 8,
            maxLength = 64)
    @Size(min = 8, max = 64)
    private String description;
}
