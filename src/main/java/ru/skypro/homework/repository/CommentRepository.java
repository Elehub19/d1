package ru.skypro.homework.repository;

import java.util.List;
import java.util.Optional;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import ru.skypro.homework.entity.CommentEntity;

public interface CommentRepository extends JpaRepository<CommentEntity, Integer> {

    List<CommentEntity> findAllByAd_IdOrderByCreatedAtAscIdAsc(Integer adId);

    Optional<CommentEntity> findByIdAndAd_Id(Integer id, Integer adId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CommentEntity c where c.id = :id and c.ad.id = :adId")
    Optional<CommentEntity> findForUpdate(Integer id, Integer adId);
}
