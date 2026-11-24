package ru.skypro.homework.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "ExtendedAd")
public class ExtendedAd {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "id объявления",
            format = "int32")
    private Integer pk;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "имя автора объявления")
    private String authorFirstName;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "фамилия автора объявления")
    private String authorLastName;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "описание объявления")
    private String description;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "логин автора объявления")
    private String email;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "ссылка на картинку объявления")
    private String image;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "телефон автора объявления")
    private String phone;

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "цена объявления",
            format = "int32")
    private Integer price;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "заголовок объявления")
    private String title;
}
