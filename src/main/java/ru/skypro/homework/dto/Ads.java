package ru.skypro.homework.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Ads")
public class Ads {

    @Schema(
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            description = "общее количество объявлений",
            format = "int32")
    private Integer count = 0;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<Ad> results = List.of();
}
