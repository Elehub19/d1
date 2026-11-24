package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.Optional;
import javax.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.skypro.homework.config.WebSecurityConfig;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;

@RestController
@SecurityRequirement(name = WebSecurityConfig.BASIC_AUTH_SCHEME)
public class CommentController {

    private static final int STUB_COMMENT_ID = 1;

    @GetMapping(path = "/ads/{id}/comments", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "getComments",
            summary = "Получение комментариев объявления",
            tags = "Комментарии")
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Comments.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    @ApiResponse(responseCode = "404", description = "Not found", content = @Content)
    public ResponseEntity<Comments> getComments(@PathVariable("id") int id) {
        return ResponseEntity.ok(new Comments());
    }

    @PostMapping(
            path = "/ads/{id}/comments",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "addComment",
            summary = "Добавление комментария к объявлению",
            tags = "Комментарии")
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Comment.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    @ApiResponse(responseCode = "404", description = "Not found", content = @Content)
    public ResponseEntity<Comment> addComment(
            @PathVariable("id") int id,
            @RequestBody(required = false) @Valid Optional<CreateOrUpdateComment> body) {
        return ResponseEntity.ok(commentResponse(STUB_COMMENT_ID, body));
    }

    @DeleteMapping("/ads/{adId}/comments/{commentId}")
    @Operation(
            operationId = "deleteComment",
            summary = "Удаление комментария",
            tags = "Комментарии")
    @ApiResponse(responseCode = "200", description = "OK", content = @Content)
    @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    @ApiResponse(responseCode = "404", description = "Not found", content = @Content)
    public ResponseEntity<Void> deleteComment(
            @PathVariable("adId") int adId, @PathVariable("commentId") int commentId) {
        return ResponseEntity.ok().build();
    }

    @PatchMapping(
            path = "/ads/{adId}/comments/{commentId}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "updateComment",
            summary = "Обновление комментария",
            tags = "Комментарии")
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content =
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Comment.class)))
    @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    @ApiResponse(responseCode = "404", description = "Not found", content = @Content)
    public ResponseEntity<Comment> updateComment(
            @PathVariable("adId") int adId,
            @PathVariable("commentId") int commentId,
            @RequestBody(required = false) @Valid Optional<CreateOrUpdateComment> body) {
        return ResponseEntity.ok(commentResponse(commentId, body));
    }

    private Comment commentResponse(int id, Optional<CreateOrUpdateComment> body) {
        Comment comment = new Comment();
        comment.setPk(id);
        body.map(CreateOrUpdateComment::getText).ifPresent(comment::setText);
        return comment;
    }
}
