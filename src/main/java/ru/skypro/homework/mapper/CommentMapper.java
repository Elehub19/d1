package ru.skypro.homework.mapper;

import java.util.List;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;

@Mapper(config = MarketplaceMapperConfig.class)
public interface CommentMapper {

    @Mapping(target = "pk", source = "id")
    @Mapping(target = "author", source = "author.id")
    @Mapping(target = "authorFirstName", source = "author.firstName")
    @Mapping(target = "authorImage", source = "author.image")
    Comment toDto(CommentEntity entity);

    List<Comment> toDtoList(List<CommentEntity> entities);

    default Comments toComments(List<CommentEntity> entities) {
        List<Comment> results = toDtoList(entities);
        Comments comments = new Comments();
        comments.setCount(results.size());
        comments.setResults(results);
        return comments;
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ad", source = "ad")
    @Mapping(target = "author", source = "author")
    @Mapping(target = "createdAt", source = "createdAt")
    CommentEntity toEntity(
            CreateOrUpdateComment details, AdEntity ad, UserEntity author, long createdAt);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ad", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void update(CreateOrUpdateComment changes, @MappingTarget CommentEntity entity);
}
