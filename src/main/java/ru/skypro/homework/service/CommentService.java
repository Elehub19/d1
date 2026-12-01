package ru.skypro.homework.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.repository.CommentRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository comments;
    private final CommentMapper mapper;
    private final AdService ads;
    private final UserService users;

    public Comments getAll(int adId) {
        ads.requireAd(adId);
        return mapper.toComments(comments.findAllByAd_IdOrderByCreatedAtAscIdAsc(adId));
    }

    @Transactional
    public Comment create(int adId, String email, CreateOrUpdateComment request) {
        CommentEntity comment =
                mapper.toEntity(
                        request,
                        ads.requireForUpdate(adId),
                        users.requireUser(email),
                        System.currentTimeMillis());
        return mapper.toDto(comments.save(comment));
    }

    @Transactional
    public Comment update(int adId, int commentId, String email, CreateOrUpdateComment request) {
        CommentEntity comment = editableComment(adId, commentId, email);
        mapper.update(request, comment);
        return mapper.toDto(comment);
    }

    @Transactional
    public void delete(int adId, int commentId, String email) {
        comments.delete(editableComment(adId, commentId, email));
    }

    private CommentEntity editableComment(int adId, int commentId, String email) {
        CommentEntity comment =
                comments.findForUpdate(commentId, adId)
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Комментарий не найден"));
        users.checkCanModify(email, comment.getAuthor());
        return comment;
    }
}
